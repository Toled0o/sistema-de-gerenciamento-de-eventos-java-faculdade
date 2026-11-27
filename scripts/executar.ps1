param([switch]$Demo)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'java-comum.ps1')
$raizProjeto = Split-Path $PSScriptRoot
$jdkEstudo = Get-JdkEstudo
& (Join-Path $PSScriptRoot 'compilar.ps1')
if ($LASTEXITCODE -and $LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Push-Location $raizProjeto
try {
    [Console]::InputEncoding = New-Object Text.UTF8Encoding($false)
    [Console]::OutputEncoding = New-Object Text.UTF8Encoding($false)
    $argumentos = @('-Dfile.encoding=UTF-8','-jar',(Join-Path $raizProjeto 'dist\sistema-eventos.jar'))
    if ($Demo) {
        $arquivoDemo = Join-Path $raizProjeto 'dados\demonstracao.dat'
        $argumentos += @('--dados',$arquivoDemo)
        if (-not (Test-Path -LiteralPath $arquivoDemo)) { $argumentos += '--demo' }
    }
    & (Join-Path $jdkEstudo 'bin\java.exe') @argumentos
    $codigoSaida = $LASTEXITCODE
} finally { Pop-Location }
exit $codigoSaida
