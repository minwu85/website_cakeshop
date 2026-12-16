<#
  Start the Cake Shop website with ONE command (Windows PowerShell).

    .\run-site.ps1                 DEMO mode: starts its own private MySQL (port 3399, data in .demo-db\),
                                   loads the tables and sample cakes, then starts the site.
                                   Needs no password of yours, no administrator rights, no Tomcat install.
    .\run-site.ps1 -UseMyMySQL     Uses YOUR MySQL and src\main\resources\jdbc.properties
                                   (MySQL must be running and the password filled in).
    .\run-site.ps1 -Stop           Stops the demo MySQL if a previous run left it running.
    .\run-site.ps1 -Port 8081      Use another web port.

  Press Ctrl+C to stop the site (the demo MySQL is stopped too; its data stays in .demo-db\).
  Delete the folder .demo-db\ to start again with empty demo data.
  Web site:  http://localhost:8080/cakeshop/      Admin:  http://localhost:8080/cakeshop/admin/login
#>
param(
    [switch]$UseMyMySQL,
    [switch]$Stop,
    [int]$Port = 8080
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root
$demoDir = Join-Path $root '.demo-db'
$dataDir = Join-Path $demoDir 'data'
$pwFile = Join-Path $demoDir 'mysql-password.txt'
$adminPwFile = Join-Path $demoDir 'admin-password.txt'
$pidFile = Join-Path $demoDir 'mysqld.pid'
$cpFile = Join-Path $demoDir 'classpath.txt'
$demoPort = 3399

function Say($text) { Write-Host $text }
function Fail($text) { Write-Host ''; Write-Host "PROBLEM: $text" -ForegroundColor Red; exit 1 }

# Programs like mysqld print normal progress messages on the error stream; PowerShell would treat that as a
# failure while $ErrorActionPreference is 'Stop'. This runs a command, hides its output and keeps $LASTEXITCODE.
function Invoke-Native([scriptblock]$command) {
    $saved = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try { & $command 2>&1 | Out-Null } finally { $ErrorActionPreference = $saved }
}

function Test-PortOpen([int]$p) {
    $c = New-Object Net.Sockets.TcpClient
    try { $c.Connect('127.0.0.1', $p); return $true } catch { return $false } finally { $c.Close() }
}

# Finds the demo MySQL by its data folder, so a MySQL service of yours can never be touched by mistake.
function Get-DemoMysqlProcesses {
    Get-CimInstance Win32_Process -Filter "Name='mysqld.exe'" -ErrorAction SilentlyContinue |
        Where-Object { $_.CommandLine -and $_.CommandLine.Contains($dataDir) }
}

# Asks the server to shut down properly (so no data is lost); kills it only if that does not work.
# (On Windows the process we start can have a child, so stopping just one PID is not enough.)
function Stop-DemoMysql {
    $ours = @(Get-DemoMysqlProcesses)
    if ($ours.Count -eq 0) { return }
    $cli = Join-Path (Split-Path $ours[0].ExecutablePath) 'mysql.exe'
    if ((Test-Path $pwFile) -and (Test-Path $cli)) {
        $env:MYSQL_PWD = (Get-Content $pwFile -Raw).Trim()
        Invoke-Native { & $cli --no-defaults -h 127.0.0.1 -P $demoPort -u root -e 'SHUTDOWN' }
        Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
        for ($i = 0; $i -lt 20; $i++) { Start-Sleep -Seconds 1; if (-not (Test-PortOpen $demoPort)) { break } }
    }
    foreach ($p in @(Get-DemoMysqlProcesses)) { Stop-Process -Id $p.ProcessId -Force -ErrorAction SilentlyContinue }
    Remove-Item $pidFile -ErrorAction SilentlyContinue
    Say 'Stopped the demo MySQL.'
}

if ($Stop) { Stop-DemoMysql; exit 0 }

# ---------- find the tools ----------
$javaHome = $null
if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) { $javaHome = $env:JAVA_HOME }
if (-not $javaHome) {
    $dirs = @('C:\Program Files\Microsoft', 'C:\Program Files\Java', 'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Amazon Corretto', 'C:\Program Files\Zulu')
    $found = Get-ChildItem $dirs -Directory -ErrorAction SilentlyContinue | Where-Object { $_.Name -match 'jdk' -and (Test-Path "$($_.FullName)\bin\java.exe") } | Sort-Object Name -Descending | Select-Object -First 1
    if ($found) { $javaHome = $found.FullName }
}
if (-not $javaHome) { $j = Get-Command java -ErrorAction SilentlyContinue; if ($j) { $javaHome = Split-Path (Split-Path $j.Source) } }
if (-not $javaHome) { Fail 'No JDK found. Install JDK 11 or newer (21 works) and run this again.' }
$env:JAVA_HOME = $javaHome

$mvn = $null
$m = Get-Command mvn.cmd -ErrorAction SilentlyContinue
if ($m) { $mvn = $m.Source }
if (-not $mvn) {
    $m = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists" -Recurse -Filter mvn.cmd -ErrorAction SilentlyContinue | Sort-Object FullName -Descending | Select-Object -First 1
    if ($m) { $mvn = $m.FullName }
}
if (-not $mvn) { Fail 'Maven not found (mvn.cmd). Install Apache Maven 3.9 and put it on the PATH.' }

Say "JDK:   $javaHome"
Say "Maven: $mvn"

# ---------- database ----------
$jdbcUrl = $null; $jdbcUser = $null; $jdbcPw = $null; $adminPw = $null
$startedMysql = $false

if ($UseMyMySQL) {
    $props = Join-Path $root 'src\main\resources\jdbc.properties'
    if (-not (Test-Path $props)) { Fail "Missing $props . Copy jdbc.properties.example to jdbc.properties and put your MySQL password in it." }
    $pwLine = Get-Content $props | Where-Object { $_ -match '^\s*jdbc\.password\s*=' } | Select-Object -First 1
    $pwVal = if ($pwLine) { ($pwLine -split '=', 2)[1].Trim() } else { '' }
    if ($pwVal -eq 'change_me') { Fail 'jdbc.properties still has the placeholder password "change_me". Open src\main\resources\jdbc.properties and type your MySQL password.' }
    if (-not (Test-PortOpen 3306)) {
        Fail ("Your MySQL is not running (nothing listens on port 3306). Open PowerShell AS ADMINISTRATOR and run:  net start MySQL80`n" +
              '         (or run .\run-site.ps1 without -UseMyMySQL to use the private demo database).')
    }
    Say 'Using YOUR MySQL with the settings in jdbc.properties. (Tables must exist: run sql\schema.sql and sql\seed.sql once.)'
} else {
    # find mysqld.exe
    $mysqld = $null
    $svc = Get-CimInstance Win32_Service -ErrorAction SilentlyContinue | Where-Object { $_.Name -like 'MySQL*' -and $_.PathName } | Select-Object -First 1
    if ($svc -and ($svc.PathName -match '^"?([^"]+?mysqld\.exe)"?')) { $mysqld = $Matches[1] }
    if (-not $mysqld) {
        $mysqld = @('C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe', 'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe') | Where-Object { Test-Path $_ } | Select-Object -First 1
    }
    if (-not $mysqld -or -not (Test-Path $mysqld)) { Fail 'mysqld.exe not found. Install MySQL 8 (the demo database uses its program files; your own MySQL service is not touched).' }
    $mysqlBin = Split-Path $mysqld
    $baseDir = Split-Path $mysqlBin
    $mysqlCli = Join-Path $mysqlBin 'mysql.exe'
    Say "MySQL program files: $baseDir"

    New-Item -ItemType Directory -Force -Path $demoDir | Out-Null
    # "first run" = set-up was never completed (no password file yet): start again from an empty data folder
    $firstRun = -not (Test-Path $pwFile)
    if ($firstRun) {
        if (Test-PortOpen $demoPort) { Fail "Something already listens on port $demoPort (an unfinished demo MySQL?). Run  .\run-site.ps1 -Stop  and try again." }
        if (Test-Path $dataDir) { Remove-Item $dataDir -Recurse -Force }
        Say 'First run: creating the private demo database (about 30 seconds)...'
        Invoke-Native { & $mysqld --no-defaults --initialize-insecure "--basedir=$baseDir" "--datadir=$dataDir" --console }
        if (-not (Test-Path (Join-Path $dataDir 'mysql'))) { Fail 'Could not initialise the demo database folder.' }
        Remove-Item $adminPwFile -ErrorAction SilentlyContinue
    }

    if (Test-PortOpen $demoPort) {
        Say "A demo MySQL is already running on port $demoPort - reusing it."
    } else {
        $a = @('--no-defaults', "--basedir=`"$baseDir`"", "--datadir=`"$dataDir`"", "--port=$demoPort", '--bind-address=127.0.0.1', '--mysqlx=OFF',
               '--character-set-server=utf8mb4', '--collation-server=utf8mb4_unicode_ci', '--console')
        $p = Start-Process -FilePath $mysqld -ArgumentList $a -WindowStyle Hidden -PassThru `
             -RedirectStandardOutput (Join-Path $demoDir 'mysqld.out.log') -RedirectStandardError (Join-Path $demoDir 'mysqld.err.log')
        $p.Id | Out-File $pidFile -Encoding ascii
        $startedMysql = $true
        $ok = $false
        for ($i = 0; $i -lt 40; $i++) { Start-Sleep -Seconds 2; if (Test-PortOpen $demoPort) { $ok = $true; break } }
        if (-not $ok) { Fail "The demo MySQL did not start. See $demoDir\mysqld.err.log" }
        Start-Sleep -Seconds 3
    }

    if ($firstRun) {
        Say 'Loading tables and sample cakes...'
        $c = @('--no-defaults', '-h', '127.0.0.1', '-P', "$demoPort", '-u', 'root', '--default-character-set=utf8mb4')
        $schema = ($root -replace '\\', '/') + '/sql/schema.sql'
        $seed = ($root -replace '\\', '/') + '/sql/seed.sql'
        $demoCakes = ($root -replace '\\', '/') + '/sql/demo-cakes.sql'
        Invoke-Native { & $mysqlCli @c -e "source $schema" }; if ($LASTEXITCODE -ne 0) { Fail 'Loading sql\schema.sql failed.' }
        Invoke-Native { & $mysqlCli @c -e "source $seed" }; if ($LASTEXITCODE -ne 0) { Fail 'Loading sql\seed.sql failed.' }
        Invoke-Native { & $mysqlCli @c -e "source $demoCakes" }; if ($LASTEXITCODE -ne 0) { Fail 'Loading sql\demo-cakes.sql failed.' }
        $pw = 'ck-' + [guid]::NewGuid().ToString('N').Substring(0, 16)
        Invoke-Native { & $mysqlCli @c -e "ALTER USER 'root'@'localhost' IDENTIFIED BY '$pw';" }; if ($LASTEXITCODE -ne 0) { Fail 'Could not set the demo password.' }
        Set-Content -Path $pwFile -Value $pw -NoNewline -Encoding ascii
        Set-Content -Path $adminPwFile -Value ('Adm-' + [guid]::NewGuid().ToString('N').Substring(0, 12)) -NoNewline -Encoding ascii
    }
    if (-not (Test-Path $pwFile)) { Fail "The demo database exists but its password file is missing. Delete the folder $demoDir and run again." }

    $jdbcUrl = "jdbc:mysql://127.0.0.1:$demoPort/cakeshop?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true"
    $jdbcUser = 'root'
    $jdbcPw = (Get-Content $pwFile -Raw).Trim()
    $adminPw = (Get-Content $adminPwFile -Raw).Trim()
}

# ---------- build ----------
Say 'Compiling the project (the first run downloads libraries and can take a few minutes)...'
& $mvn -B -q -Prun test-compile
if ($LASTEXITCODE -ne 0) { Fail 'Compilation failed. Run: mvn -Prun test-compile   to see the errors.' }
New-Item -ItemType Directory -Force -Path $demoDir | Out-Null
if (-not (Test-Path $cpFile) -or ((Get-Item $cpFile).LastWriteTime -lt (Get-Item (Join-Path $root 'pom.xml')).LastWriteTime)) {
    & $mvn -B -q -Prun dependency:build-classpath "-Dmdep.outputFile=$cpFile" '-Dmdep.includeScope=test'
    if ($LASTEXITCODE -ne 0) { Fail 'Could not resolve the class path (internet needed the first time).' }
}
$cp = 'target\test-classes;target\classes;' + (Get-Content $cpFile -Raw).Trim()

if (Test-PortOpen $Port) { if ($startedMysql) { Stop-DemoMysql }; Fail "Port $Port is already in use. Close the other program or run:  .\run-site.ps1 -Port 8081" }

# ---------- run ----------
if ($jdbcUrl) {
    $env:JDBC_URL = $jdbcUrl; $env:JDBC_USERNAME = $jdbcUser; $env:JDBC_PASSWORD = $jdbcPw
    $env:ADMIN_INIT_PASSWORD = $adminPw
}
Say ''
Say '================================================================'
Say " Website : http://localhost:$Port/cakeshop/"
Say " Admin   : http://localhost:$Port/cakeshop/admin/login"
if ($adminPw) {
    Say '           user: superadmin'
    Say "           password: $adminPw   (also saved in .demo-db\admin-password.txt)"
} else {
    Say '           (the first admin is created from admin.init.password in jdbc.properties)'
}
Say ' Stop with Ctrl+C.'
Say '================================================================'
Say ''
try {
    & "$javaHome\bin\java.exe" "-Dport=$Port" -cp $cp com.cakeshop.dev.DevServer
} finally {
    if ($startedMysql) { Stop-DemoMysql }
}
