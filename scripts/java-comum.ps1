# Localiza um JDK 17+ sem mudar o Java padrão dos outros programas.
function Get-JdkEstudo {
    $candidatos = @()
    if ($env:JAVA_HOME) { $candidatos += $env:JAVA_HOME }
    $javacComando = Get-Command javac -ErrorAction SilentlyContinue
    if ($javacComando) { $candidatos += Split-Path (Split-Path $javacComando.Source) }
    $pastaLocal = Join-Path $env:LOCALAPPDATA 'FerramentasEstudo\jdk17'
    if (Test-Path -LiteralPath $pastaLocal) {
        $candidatos += Get-ChildItem -LiteralPath $pastaLocal -Directory | Select-Object -ExpandProperty FullName
    }
    foreach ($candidato in $candidatos) {
        $compilador = Join-Path $candidato 'bin\javac.exe'
        if (Test-Path -LiteralPath $compilador) {
            $versao = & $compilador -version 2>&1 | Out-String
            if ($versao -match 'javac (\d+)' -and [int]$Matches[1] -ge 17) { return $candidato }
        }
    }
    throw 'Instale um JDK 17 ou superior e configure JAVA_HOME. Veja o README.'
}
