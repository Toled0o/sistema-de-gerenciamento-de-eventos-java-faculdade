$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'java-comum.ps1')
$raizProjeto = Split-Path $PSScriptRoot
$jdkEstudo = Get-JdkEstudo
& (Join-Path $PSScriptRoot 'compilar.ps1')
$testesClasses = Join-Path $raizProjeto 'build\testes'
New-Item -ItemType Directory -Path $testesClasses -Force | Out-Null
$classes = Join-Path $raizProjeto 'build\classes'
$fontesTeste = Get-ChildItem -LiteralPath (Join-Path $raizProjeto 'tests') -Filter '*.java' -Recurse |
    ForEach-Object { '"' + $_.FullName.Replace('\','/') + '"' }
$lista = Join-Path $raizProjeto 'build\fontes-testes.txt'
[IO.File]::WriteAllLines($lista,[string[]]$fontesTeste,(New-Object Text.UTF8Encoding($false)))
& (Join-Path $jdkEstudo 'bin\javac.exe') -encoding UTF-8 --release 17 -Xlint:all -cp $classes -d $testesClasses "@$lista"
if ($LASTEXITCODE -ne 0) { throw 'Falha ao compilar testes.' }
& (Join-Path $jdkEstudo 'bin\java.exe') '-Dfile.encoding=UTF-8' -cp "$classes;$testesClasses" br.edu.eventos.TesteSistema
if ($LASTEXITCODE -ne 0) { throw 'Os testes falharam.' }
