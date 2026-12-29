[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$RepoUrl = 'https://github.com/L0nker/lonely-fit.git'
$ExpectedVersion = '1.0.61'
$ProjectRoot = $PSScriptRoot
$ExpectedGradle = Join-Path $ProjectRoot 'app/build.gradle.kts'

function Invoke-Git {
    param([Parameter(ValueFromRemainingArguments = $true)][string[]]$GitArgs)
    & git @GitArgs
    if ($LASTEXITCODE -ne 0) {
        throw "Comando Git falhou: git $($GitArgs -join ' ') (exit $LASTEXITCODE)"
    }
}

function Get-GitOutput {
    param([Parameter(ValueFromRemainingArguments = $true)][string[]]$GitArgs)
    $output = & git @GitArgs
    if ($LASTEXITCODE -ne 0) {
        throw "Consulta Git falhou: git $($GitArgs -join ' ') (exit $LASTEXITCODE)"
    }
    return $output
}

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw 'Git não foi encontrado. Instale o Git for Windows e tente novamente.'
}
if (-not (Test-Path -LiteralPath $ExpectedGradle)) {
    throw 'Execute este script na raiz do projeto Lonely Fit extraído do ZIP 1.0.61.'
}

$gradleText = Get-Content -LiteralPath $ExpectedGradle -Raw
if ($gradleText -notmatch 'versionName\s*=\s*"1\.0\.61"' -or $gradleText -notmatch 'versionCode\s*=\s*62') {
    throw 'A pasta atual não corresponde ao Lonely Fit 1.0.61 (versionCode 62). Nenhuma publicação foi feita.'
}

$gifCount = @(Get-ChildItem -LiteralPath (Join-Path $ProjectRoot 'app/src/main/assets/exercise_media/offline/gifs') -Filter '*.gif' -File -ErrorAction Stop).Count
if ($gifCount -ne 22) {
    throw "Esperados 22 GIFs offline, encontrados $gifCount. Nenhuma publicação foi feita."
}

$stagingParent = Join-Path ([System.IO.Path]::GetTempPath()) ("LonelyFit-1.0.61-publish-" + [guid]::NewGuid().ToString('N'))
$clonePath = Join-Path $stagingParent 'repo'
New-Item -ItemType Directory -Path $stagingParent | Out-Null

try {
    Write-Host 'Clonando a main atual...' -ForegroundColor Cyan
    Invoke-Git clone --branch main --single-branch $RepoUrl $clonePath

    $remotePaths = @(Get-GitOutput -GitArgs @('-C', $clonePath, 'ls-tree', '-r', '--name-only', 'origin/main'))
    if ($remotePaths.Count -ne 1 -or $remotePaths[0] -ne 'README.md') {
        throw 'A main não contém apenas o README inicial. Para proteger alterações remotas, a publicação foi interrompida sem force-push.'
    }

    $remoteReadme = (Get-GitOutput -GitArgs @('-C', $clonePath, 'show', 'origin/main:README.md')) -join "`n"
    if ($remoteReadme.Trim() -ne '# lonely-fit') {
        throw 'O README remoto já foi alterado. Para não sobrescrever trabalho existente, a publicação foi interrompida.'
    }

    Write-Host 'Copiando a versão 1.0.61 para a cópia local da main...' -ForegroundColor Cyan
    $excludeDirectories = @('.git', '.gradle', '.idea', 'build')
    $excludeFiles = @('local.properties')

    function Copy-ProjectTree {
        param([string]$Source, [string]$Destination)
        foreach ($item in Get-ChildItem -LiteralPath $Source -Force) {
            if ($item.PSIsContainer) {
                if ($excludeDirectories -contains $item.Name) { continue }
                $targetDir = Join-Path $Destination $item.Name
                New-Item -ItemType Directory -Path $targetDir -Force | Out-Null
                Copy-ProjectTree -Source $item.FullName -Destination $targetDir
            } else {
                if ($excludeFiles -contains $item.Name) { continue }
                Copy-Item -LiteralPath $item.FullName -Destination (Join-Path $Destination $item.Name) -Force
            }
        }
    }

    Copy-ProjectTree -Source $ProjectRoot -Destination $clonePath

    Push-Location $clonePath
    try {
        Invoke-Git add --all
        & git diff --cached --quiet
        if ($LASTEXITCODE -eq 0) {
            throw 'Nenhuma alteração foi preparada. O pacote pode já estar publicado.'
        }
        if ($LASTEXITCODE -gt 1) {
            throw 'Não foi possível verificar as alterações preparadas.'
        }

        Write-Host 'Resumo do commit:' -ForegroundColor Cyan
        Invoke-Git diff --cached --stat

        try { & git var GIT_AUTHOR_IDENT *> $null; $identityOk = ($LASTEXITCODE -eq 0) } catch { $identityOk = $false }
        if (-not $identityOk) {
            Invoke-Git config user.name 'Kelvin Ilario de Carvalho'
            Invoke-Git config user.email '145868697+L0nker@users.noreply.github.com'
        }

        Invoke-Git commit -m 'Publica Lonely Fit Android 1.0.61'
        $commit = (Get-GitOutput rev-parse HEAD).Trim()
        Write-Host "Enviando commit $commit para origin/main..." -ForegroundColor Cyan
        Invoke-Git push origin HEAD:main
        Write-Host "Publicação concluída: https://github.com/L0nker/lonely-fit/tree/main" -ForegroundColor Green
        Write-Host "Commit: $commit" -ForegroundColor Green
    }
    finally {
        Pop-Location
    }
}
finally {
    if (Test-Path -LiteralPath $stagingParent) {
        Remove-Item -LiteralPath $stagingParent -Recurse -Force
    }
}
