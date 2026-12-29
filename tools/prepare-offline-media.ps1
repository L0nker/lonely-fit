[CmdletBinding()]
param(
    [switch]$Force
)

$ErrorActionPreference = 'Stop'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$CatalogPath = Join-Path $PSScriptRoot 'exercise-media-catalog.json'
$AssetsRoot = Join-Path $ProjectRoot 'app/src/main/assets/exercise_media'
$OfflineRoot = Join-Path $AssetsRoot 'offline'
$WebpRoot = Join-Path $OfflineRoot 'webp'
$VideoRoot = Join-Path $OfflineRoot 'videos'
$GifRoot = Join-Path $OfflineRoot 'gifs'
$FlowRoot = Join-Path $AssetsRoot 'flow-svg'
$FlowCatalogPath = Join-Path $AssetsRoot 'flow-exercises.json'
$ManifestPath = Join-Path $AssetsRoot 'offline-manifest.json'
$PackVersion = "1.0.61-media-pack-1-$([DateTime]::UtcNow.ToString('yyyyMMddHHmmss'))"

$VideoCatalogUrls = @(
    'https://raw.githubusercontent.com/harshvishu/free-exercise-db-with-videos/main/data/exercises.json',
    'https://cdn.jsdelivr.net/gh/harshvishu/free-exercise-db-with-videos@main/data/exercises.json'
)
$FlowCatalogUrls = @(
    'https://raw.githubusercontent.com/ozansozuozgit/flow-exercise-dataset/main/data/exercises.json',
    'https://cdn.jsdelivr.net/gh/ozansozuozgit/flow-exercise-dataset@main/data/exercises.json'
)
$WebpBases = @(
    'https://raw.githubusercontent.com/MarvinNazari/exercise-images/main/images',
    'https://cdn.jsdelivr.net/gh/MarvinNazari/exercise-images@main/images'
)

function Normalize-Name([string]$Value) {
    if ([string]::IsNullOrWhiteSpace($Value)) { return '' }
    $normalized = $Value.Normalize([Text.NormalizationForm]::FormD)
    $builder = [Text.StringBuilder]::new()
    foreach ($char in $normalized.ToCharArray()) {
        if ([Globalization.CharUnicodeInfo]::GetUnicodeCategory($char) -ne [Globalization.UnicodeCategory]::NonSpacingMark) {
            [void]$builder.Append($char)
        }
    }
    return ([regex]::Replace($builder.ToString().ToLowerInvariant(), '[^a-z0-9]+', ' ')).Trim() -replace '\s+', ' '
}

function ConvertTo-Slug([string]$Value) {
    return (Normalize-Name $Value) -replace ' ', '-'
}

function Invoke-Download([string]$Url, [string]$Destination) {
    if (-not $Force -and (Test-Path $Destination) -and (Get-Item $Destination).Length -gt 0) { return $true }
    $parent = Split-Path -Parent $Destination
    New-Item -ItemType Directory -Force -Path $parent | Out-Null
    $partial = "$Destination.part"
    Remove-Item $partial -Force -ErrorAction SilentlyContinue
    try {
        Invoke-WebRequest -Uri $Url -OutFile $partial -TimeoutSec 45 -UseBasicParsing -Headers @{ 'User-Agent' = 'LonelyFit-Offline-Media-Pack/1.0' }
        if (-not (Test-Path $partial) -or (Get-Item $partial).Length -lt 80) { throw 'Arquivo baixado vazio ou incompleto.' }
        Move-Item $partial $Destination -Force
        return $true
    } catch {
        Remove-Item $partial -Force -ErrorAction SilentlyContinue
        return $false
    }
}

function Test-Webp([string]$Path) {
    try {
        $bytes = [IO.File]::ReadAllBytes($Path)
        return $bytes.Length -gt 16 -and [Text.Encoding]::ASCII.GetString($bytes, 0, 4) -eq 'RIFF' -and [Text.Encoding]::ASCII.GetString($bytes, 8, 4) -eq 'WEBP'
    } catch { return $false }
}

function Test-Mp4([string]$Path) {
    try {
        $stream = [IO.File]::OpenRead($Path)
        try {
            $header = New-Object byte[] 12
            if ($stream.Read($header, 0, 12) -ne 12) { return $false }
            return [Text.Encoding]::ASCII.GetString($header, 4, 4) -eq 'ftyp' -and $stream.Length -gt 1024
        } finally { $stream.Dispose() }
    } catch { return $false }
}

function Test-Svg([string]$Path) {
    try {
        $text = Get-Content -Raw -LiteralPath $Path
        return $text.Length -gt 80 -and $text -match '<svg\b'
    } catch { return $false }
}

function Get-JsonArray([string[]]$Urls, [string]$Label) {
    foreach ($url in $Urls) {
        try {
            Write-Host "Obtendo catálogo ${Label}: $url" -ForegroundColor DarkGray
            $response = Invoke-RestMethod -Uri $url -TimeoutSec 45 -Headers @{ 'User-Agent' = 'LonelyFit-Offline-Media-Pack/1.0' }
            if ($response -is [System.Array]) { return ,$response }
            if ($response.data -is [System.Array]) { return ,$response.data }
        } catch { Write-Warning "Falha em $url : $($_.Exception.Message)" }
    }
    throw "Não foi possível obter o catálogo $Label. Verifique a internet e tente novamente."
}

function Get-VideoMatch($Profile, $Records) {
    if ($null -eq $Profile) { return $null }
    $accepted = @($Profile.accepted | ForEach-Object { Normalize-Name $_ })
    if ($accepted.Count -eq 0) { return $null }
    $exact = @($Records | Where-Object { (Normalize-Name $_.name) -in $accepted })
    $aliasMatches = @($Records | Where-Object {
        $name = Normalize-Name $_.name
        $name -notin $accepted -and @($_.aliases | ForEach-Object { Normalize-Name $_ } | Where-Object { $_ -in $accepted }).Count -gt 0
    })
    foreach ($record in @($exact) + @($aliasMatches)) {
        $male = [string]$record.videos.male
        $female = [string]$record.videos.female
        $ordered = if ($Profile.prefer_female) { @($female, $male) } else { @($male, $female) }
        foreach ($url in $ordered) {
            if ($url -match '^https://pub-585d42eb1aa64a67aedf483ec328d3fe\.r2\.dev/exercise-videos/(male|female)/[A-Za-z0-9._-]+\.mp4$') {
                $matchKind = if ($exact -contains $record) { 'exact-name' } else { 'allowlisted-alias' }
                return [pscustomobject]@{ Record = $record; Url = $url; Match = $matchKind }
            }
        }
    }
    return $null
}

function Get-FlowMatch($Profile, $Records) {
    if ($null -eq $Profile) { return $null }
    $accepted = @($Profile.accepted | ForEach-Object { Normalize-Name $_ })
    foreach ($record in $Records) {
        if ((Normalize-Name $record.name) -notin $accepted) { continue }
        if ($record.mediaStatus -ne 'custom-svg') { continue }
        if ($record.animation.license -ne 'CC0-1.0') { continue }
        $id = [string]$record.id
        if ($id -notmatch '^[A-Za-z0-9_-]{1,12}$') { continue }
        $frames = @($record.animation.frames)
        if ($frames.Count -lt 2 -or $frames.Count -gt 4) { continue }
        $valid = $true
        foreach ($path in $frames) { if ([string]$path -notmatch "^assets/$([regex]::Escape($id))/frame-0[0-3]\.svg$") { $valid = $false } }
        if ($valid) { return $record }
    }
    return $null
}

if (-not (Test-Path $CatalogPath)) { throw "Catálogo local não encontrado: $CatalogPath" }
# Windows PowerShell 5.1 can emit a top-level JSON array as a single pipeline
# object. Wrapping that pipeline in @() then reports Count=1 for a 75-item array.
# Read the text first and preserve the parsed array without adding an extra layer.
$catalogJson = [IO.File]::ReadAllText($CatalogPath, [Text.Encoding]::UTF8)
$catalogValue = ConvertFrom-Json -InputObject $catalogJson
if ($null -eq $catalogValue) { throw "O catálogo local está vazio ou contém JSON inválido: $CatalogPath" }
if ($catalogValue -is [System.Array]) {
    $Exercises = $catalogValue
} else {
    $Exercises = @($catalogValue)
}
$exerciseCount = if ($Exercises -is [System.Array]) { $Exercises.Length } else { 1 }
if ($exerciseCount -ne 75) {
    $parsedType = if ($null -eq $catalogValue) { 'null' } else { $catalogValue.GetType().FullName }
    throw "O catálogo esperado contém 75 exercícios; foram encontrados $exerciseCount (tipo lido: $parsedType)."
}
Write-Host "Catálogo local validado: $exerciseCount exercícios." -ForegroundColor Green

New-Item -ItemType Directory -Force -Path $GifRoot, $WebpRoot, $VideoRoot, $FlowRoot | Out-Null
$VideoRecords = Get-JsonArray $VideoCatalogUrls 'MP4'
$FlowRecords = Get-JsonArray $FlowCatalogUrls 'SVG'
$ManifestEntries = [Collections.Generic.List[object]]::new()
$UsedFlowEntries = [Collections.Generic.List[object]]::new()
$Unresolved = [Collections.Generic.List[string]]::new()
$Counts = @{ gif = 0; webpPair = 0; mp4 = 0; svg = 0 }

foreach ($exercise in $Exercises) {
    $name = [string]$exercise.name
    $slug = ConvertTo-Slug $name
    $profile = $exercise.video_profile
    $files = [Collections.Generic.List[string]]::new()
    $type = $null
    $sourceName = $null
    $matchKind = $null

    $localGifRelative = "offline/gifs/$slug.gif"
    $localGif = Join-Path $AssetsRoot $localGifRelative
    if ((Test-Path $localGif) -and (Get-Item $localGif).Length -gt 5000) {
        $type = 'gif'
        $files.Add($localGifRelative)
        $sourceName = 'Lonely Fit generated GIF'
        $Counts.gif++
    }

    if (-not $type -and $exercise.demo_id) {
        $id = [string]$exercise.demo_id
        $directory = Join-Path $WebpRoot $id
        $startPath = Join-Path $directory 'start.webp'
        $endPath = Join-Path $directory 'end.webp'
        $startOk = $false; $endOk = $false
        foreach ($base in $WebpBases) {
            if (-not $startOk) {
                $startOk = (Invoke-Download "$base/$id/start.webp" $startPath) -and (Test-Webp $startPath)
                if (-not $startOk) { Remove-Item $startPath -Force -ErrorAction SilentlyContinue }
            }
            if (-not $endOk) {
                $endOk = (Invoke-Download "$base/$id/end.webp" $endPath) -and (Test-Webp $endPath)
                if (-not $endOk) { Remove-Item $endPath -Force -ErrorAction SilentlyContinue }
            }
            if ($startOk -and $endOk) { break }
        }
        if ($startOk -and $endOk) {
            $type = 'webpPair'
            $files.Add("offline/webp/$id/start.webp")
            $files.Add("offline/webp/$id/end.webp")
            $sourceName = 'MarvinNazari/exercise-images'
            $matchKind = 'mapped-id'
            $Counts.webpPair++
        }
    }

    if (-not $type) {
        $videoMatch = Get-VideoMatch $profile $VideoRecords
        if ($null -ne $videoMatch) {
            $videoPath = Join-Path $VideoRoot "$slug.mp4"
            if ((Invoke-Download $videoMatch.Url $videoPath) -and (Test-Mp4 $videoPath)) {
                $type = 'mp4'
                $files.Add("offline/videos/$slug.mp4")
                $sourceName = [string]$videoMatch.Record.name
                $matchKind = [string]$videoMatch.Match
                $Counts.mp4++
            } else {
                Remove-Item $videoPath -Force -ErrorAction SilentlyContinue
            }
        }
    }

    if (-not $type) {
        $flowMatch = Get-FlowMatch $profile $FlowRecords
        if ($null -ne $flowMatch) {
            $id = [string]$flowMatch.id
            $destinationDir = Join-Path $FlowRoot $id
            New-Item -ItemType Directory -Force -Path $destinationDir | Out-Null
            $allOk = $true
            $index = 0
            foreach ($relative in @($flowMatch.animation.frames)) {
                $file = Join-Path $destinationDir "frame-$index.svg"
                $url = "https://raw.githubusercontent.com/ozansozuozgit/flow-exercise-dataset/main/$relative"
                $mirror = "https://cdn.jsdelivr.net/gh/ozansozuozgit/flow-exercise-dataset@main/$relative"
                $ok = (Invoke-Download $url $file) -and (Test-Svg $file)
                if (-not $ok) {
                    Remove-Item $file -Force -ErrorAction SilentlyContinue
                    $ok = (Invoke-Download $mirror $file) -and (Test-Svg $file)
                }
                if (-not $ok) { $allOk = $false; break }
                $files.Add("flow-svg/$id/frame-$index.svg")
                $index++
            }
            if ($allOk -and $files.Count -ge 2) {
                $type = 'svg'
                $sourceName = [string]$flowMatch.name
                $matchKind = 'exact-name-cc0'
                if (-not ($UsedFlowEntries | Where-Object { $_.id -eq $flowMatch.id })) { $UsedFlowEntries.Add($flowMatch) }
                $Counts.svg++
            } else {
                Remove-Item $destinationDir -Recurse -Force -ErrorAction SilentlyContinue
                $files.Clear()
            }
        }
    }

    if (-not $type) {
        $Unresolved.Add($name)
        Write-Warning "Sem mídia exata disponível no catálogo: $name"
        continue
    }

    $ManifestEntries.Add([pscustomobject]@{
        name = $name
        slug = $slug
        mediaType = $type
        source = $sourceName
        match = $matchKind
        files = $files.ToArray()
    })
    Write-Host ("OK  {0,-42} {1}" -f $name, $type) -ForegroundColor Green
}

$manifest = [pscustomobject]@{
    version = $PackVersion
    createdAtUtc = [DateTime]::UtcNow.ToString('o')
    exerciseCount = $Exercises.Count
    resolvedCount = $ManifestEntries.Count
    complete = ($Unresolved.Count -eq 0 -and $ManifestEntries.Count -eq $Exercises.Count)
    counts = $Counts
    exercises = @($ManifestEntries)
    unresolved = @($Unresolved)
    sources = @(
        [pscustomobject]@{ name = 'MarvinNazari/exercise-images'; license = 'CC0-1.0'; url = 'https://github.com/MarvinNazari/exercise-images' },
        [pscustomobject]@{ name = 'harshvishu/free-exercise-db-with-videos'; license = 'MIT code/metadata; videos subject to source credits'; url = 'https://github.com/harshvishu/free-exercise-db-with-videos' },
        [pscustomobject]@{ name = 'ozansozuozgit/flow-exercise-dataset'; license = 'Only entries individually marked CC0-1.0 are accepted'; url = 'https://github.com/ozansozuozgit/flow-exercise-dataset' }
    )
}
$manifestJson = ConvertTo-Json -InputObject $manifest -Depth 80
[IO.File]::WriteAllText($ManifestPath, $manifestJson, [Text.UTF8Encoding]::new($false))
if ($UsedFlowEntries.Count -gt 0) {
    $usedFlowJson = ConvertTo-Json -InputObject $UsedFlowEntries.ToArray() -Depth 80
    [IO.File]::WriteAllText($FlowCatalogPath, $usedFlowJson, [Text.UTF8Encoding]::new($false))
} else {
    Remove-Item $FlowCatalogPath -Force -ErrorAction SilentlyContinue
}
[IO.File]::WriteAllText((Join-Path $AssetsRoot 'pack-version.txt'), $PackVersion, [Text.UTF8Encoding]::new($false))

Write-Host ''
Write-Host 'Resumo do pacote offline:' -ForegroundColor Cyan
Write-Host "  Exercícios resolvidos: $($ManifestEntries.Count)/$($Exercises.Count)"
Write-Host "  GIFs locais:          $($Counts.gif)"
Write-Host "  Pares WebP locais:    $($Counts.webpPair)"
Write-Host "  Vídeos MP4 locais:    $($Counts.mp4)"
Write-Host "  Animações SVG locais: $($Counts.svg)"
Write-Host "  Sem mídia:            $($Unresolved.Count)"

if ($Unresolved.Count -gt 0) {
    Write-Host 'Não compile ainda. Estes exercícios não receberam uma mídia exata e precisam de revisão:' -ForegroundColor Red
    $Unresolved | ForEach-Object { Write-Host " - $_" -ForegroundColor Red }
    exit 2
}

Write-Host 'Pacote validado: os 75 exercícios possuem uma mídia local. A reprodução pode funcionar sem internet depois de compilar e instalar este APK.' -ForegroundColor Green
