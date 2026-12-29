[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$RepoUrl = 'https://github.com/L0nker/lonely-fit.git'

function Invoke-Git {
    param([Parameter(ValueFromRemainingArguments = $true)][string[]]$GitArgs)
    & git @GitArgs
    if ($LASTEXITCODE -ne 0) {
        throw "Comando git falhou: git $($GitArgs -join ' ') (exit $LASTEXITCODE)"
    }
}

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw 'Git não foi encontrado. Instale o Git for Windows e tente novamente.'
}

$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$TempRoot = Join-Path $env:TEMP ("lonely-fit-publish-" + [guid]::NewGuid().ToString('N'))

try {
    Write-Host 'Clonando a branch main atual...' -ForegroundColor Cyan
    Invoke-Git clone --branch main --single-branch $RepoUrl $TempRoot

    # Replace only the temporary checkout contents. The user's source folder is untouched.
    Get-ChildItem -LiteralPath $TempRoot -Force |
        Where-Object { $_.Name -ne '.git' } |
        Remove-Item -Recurse -Force

    $robocopyArgs = @(
        $ProjectRoot, $TempRoot, '/E', '/R:2', '/W:2',
        '/XD', '.git', '.gradle', '.idea', 'build',
        '/XF', 'local.properties', '*.iml'
    )
    & robocopy @robocopyArgs | Out-Host
    if ($LASTEXITCODE -gt 7) {
        throw "Falha ao copiar os arquivos do projeto (robocopy exit $LASTEXITCODE)."
    }

    Push-Location $TempRoot
    try {
        Invoke-Git add --all
        & git diff --cached --quiet
        if ($LASTEXITCODE -eq 0) {
            Write-Host 'A branch main já contém exatamente estes arquivos. Nenhum commit necessário.' -ForegroundColor Yellow
        } elseif ($LASTEXITCODE -eq 1) {
            Invoke-Git commit -m 'Atualiza Lonely Fit Android para 1.0.62'
            Invoke-Git push origin main
        } else {
            throw 'Não foi possível verificar as alterações preparadas no Git.'
        }
    } finally {
        Pop-Location
    }

    Write-Host 'Publicação verificada em https://github.com/L0nker/lonely-fit/tree/main' -ForegroundColor Green
} finally {
    if (Test-Path -LiteralPath $TempRoot) {
        Remove-Item -LiteralPath $TempRoot -Recurse -Force -ErrorAction SilentlyContinue
    }
}
