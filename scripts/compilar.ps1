$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'java-comum.ps1')
$raizProjeto = Split-Path $PSScriptRoot
$jdkEstudo = Get-JdkEstudo
$classes = Join-Path $raizProjeto 'build\classes'
$distribuicao = Join-Path $raizProjeto 'dist'
New-Item -ItemType Directory -Path $classes,$distribuicao -Force | Out-Null
$fontes = Get-ChildItem -LiteralPath (Join-Path $raizProjeto 'src') -Filter '*.java' -Recurse |
    ForEach-Object { '"' + $_.FullName.Replace('\','/') + '"' }
$listaFontes = Join-Path $raizProjeto 'build\fontes.txt'
[IO.File]::WriteAllLines($listaFontes, [string[]]$fontes, (New-Object Text.UTF8Encoding($false)))
& (Join-Path $jdkEstudo 'bin\javac.exe') -encoding UTF-8 --release 17 -Xlint:all -d $classes "@$listaFontes"
if ($LASTEXITCODE -ne 0) { throw "Compilação falhou: $LASTEXITCODE" }
& (Join-Path $jdkEstudo 'bin\jar.exe') --create --file (Join-Path $distribuicao 'sistema-eventos.jar') --main-class br.edu.eventos.Aplicacao -C $classes .
if ($LASTEXITCODE -ne 0) { throw "Criação do JAR falhou: $LASTEXITCODE" }
Write-Host "Compilação OK: $distribuicao\sistema-eventos.jar"
