# Build, test and run / 构建、测试与运行 (Windows)

Verified on 2026-12-07: JDK 21 (Microsoft build), Maven 3.9.16, MySQL 8.0 (Windows service `MySQL80`).
已在 2026-12-07 验证：JDK 21、Maven 3.9.16、MySQL 8.0（Windows 服务 `MySQL80`）。

## 0. Easiest: one command / 最简单：一条命令

```powershell
Set-Location D:\minwu\Project\website_cakeshop
.\run-site.ps1
```

See the header of `run-site.ps1` for the options (`-UseMyMySQL`, `-Stop`, `-Port`). If PowerShell refuses to run scripts: `powershell -ExecutionPolicy Bypass -File .\run-site.ps1`.
选项见 `run-site.ps1` 开头（`-UseMyMySQL`、`-Stop`、`-Port`）。如果 PowerShell 拒绝运行脚本：`powershell -ExecutionPolicy Bypass -File .\run-site.ps1`。

## 1. Paths on this machine / 本机路径

| Tool | Path |
| --- | --- |
| JDK | `C:\Program Files\Microsoft\jdk-21.0.12.101-hotspot` |
| Maven | `C:\Users\minwu\.m2\wrapper\dists\apache-maven-3.9.16\56ba1f9f\bin\mvn.cmd` (not on PATH) |
| MySQL client | `D:\minwu\App\MySQL\MySQL Server 8.0\bin\mysql.exe` (not on PATH) |

PowerShell, once per window / 每个 PowerShell 窗口先执行一次:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-21.0.12.101-hotspot'
$mvn = 'C:\Users\minwu\.m2\wrapper\dists\apache-maven-3.9.16\56ba1f9f\bin\mvn.cmd'
$mysql = 'D:\minwu\App\MySQL\MySQL Server 8.0\bin\mysql.exe'
Set-Location D:\minwu\Project\website_cakeshop
```

## 2. Unit tests (no database needed) / 单元测试（无需数据库）

```powershell
& $mvn -B test
```

## 3. Database / 数据库

1. Copy `src\main\resources\jdbc.properties.example` to `src\main\resources\jdbc.properties` and put YOUR MySQL password in it. The file is git-ignored; never commit it.
   复制示例文件为 `jdbc.properties` 并填入你自己的 MySQL 密码；该文件已被 git 忽略，不要提交。
2. Create the tables and sample data. PowerShell has no `<` redirect, so pipe the files in:
   PowerShell 不支持 `<` 重定向，请用管道：

```powershell
Get-Content sql\schema.sql -Raw -Encoding UTF8 | & $mysql -u root -p --default-character-set=utf8mb4
Get-Content sql\seed.sql   -Raw -Encoding UTF8 | & $mysql -u root -p --default-character-set=utf8mb4
```

   `schema.sql` DROPS and recreates every table in the `cakeshop` database: run it only on a database you can lose. / `schema.sql` 会删除并重建 `cakeshop` 库中的所有表，只在可以清空的库上执行。
3. Upgrading an older 0.1–0.4 database: run `sql\migrations\0.5.0.sql` instead of `schema.sql`.

## 4. Database tests / 数据库测试

```powershell
& $mvn -B test -Pdb
```

Runs `ConnectionDbTest` and `OrderFlowDbTest` against the real MySQL; every test rolls back, so the data stays as it was.
运行 `ConnectionDbTest` 和 `OrderFlowDbTest`；每个测试结束后都会回滚，数据保持原样。

## 4a. A private throw-away MySQL for testing / 用于测试的独立临时 MySQL

Does not touch your own MySQL80 service, needs no administrator rights and no password of yours: it uses its own data folder, port 3399 and a generated password. Stop it with `Stop-Process` when done.
不会动你自己的 MySQL80 服务，不需要管理员权限，也不需要你的密码：它使用独立的数据目录、3399 端口和随机生成的密码。用完用 `Stop-Process` 停止。

```powershell
$base = 'D:\minwu\App\MySQL\MySQL Server 8.0'; $data = "$env:TEMP\cakeshop-mysql\data"
& "$base\bin\mysqld.exe" --no-defaults --initialize-insecure "--basedir=$base" "--datadir=$data" --console
# quote paths that contain spaces, otherwise Start-Process splits them:
$srv = Start-Process "$base\bin\mysqld.exe" -WindowStyle Hidden -PassThru -ArgumentList @('--no-defaults', "--basedir=`"$base`"", "--datadir=`"$data`"", '--port=3399', '--bind-address=127.0.0.1', '--mysqlx=OFF', '--console')
$cli = "$base\bin\mysql.exe"; $c = @('--no-defaults', '-h', '127.0.0.1', '-P', '3399', '-u', 'root')
& $cli @c -e "source D:/minwu/Project/website_cakeshop/sql/schema.sql"
& $cli @c -e "source D:/minwu/Project/website_cakeshop/sql/seed.sql"
$pw = 'ck-' + [guid]::NewGuid().ToString('N').Substring(0, 16)
& $cli @c -e "ALTER USER 'root'@'localhost' IDENTIFIED BY '$pw';"
```

Hand the connection to Maven or the dev server with ENVIRONMENT VARIABLES (not `-D...` options: `mvn.cmd` is a batch file and the `&` in the JDBC URL cuts the command line). Spring reads `JDBC_URL`, `JDBC_USERNAME`, `JDBC_PASSWORD` and `ADMIN_INIT_PASSWORD` instead of `jdbc.properties`:
用环境变量把连接信息交给 Maven 或开发服务器（不要用 `-D...`：`mvn.cmd` 是批处理文件，JDBC 地址中的 `&` 会截断命令行）。Spring 会优先读取 `JDBC_URL`、`JDBC_USERNAME`、`JDBC_PASSWORD`、`ADMIN_INIT_PASSWORD`，而不是 `jdbc.properties`：

```powershell
$env:JDBC_URL = 'jdbc:mysql://127.0.0.1:3399/cakeshop?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true'
$env:JDBC_USERNAME = 'root'; $env:JDBC_PASSWORD = $pw
& $mvn -B test -Pdb
```

## 4b. Click-through of the running site / 对运行中的网站逐项点击检查

`tools\clickthrough.ps1` sends real HTTP requests to `http://localhost:8080/cakeshop` and checks 67 things: public pages, English/中文, registration, sign-in, profile, address book, cart, order, demo payment, admin order handling, reviews, disabling a customer, CSRF, 404s and access rules. Start the site first (section 5a, with the same environment variables plus `$env:ADMIN_INIT_PASSWORD = '...'` for the first super admin), then:
`tools\clickthrough.ps1` 向 `http://localhost:8080/cakeshop` 发送真实的 HTTP 请求并检查 67 项。先按 5a 启动网站（设置同样的环境变量，并用 `$env:ADMIN_INIT_PASSWORD` 创建第一个超级管理员），然后：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File tools\clickthrough.ps1 -AdminPw '<the ADMIN_INIT_PASSWORD you used>'
```

It creates test customers and orders in the database it talks to, so use only the private database above.
它会在所连接的数据库里创建测试顾客和订单，所以只能对上面的临时数据库使用。

## 5a. Quick start without installing Tomcat / 不安装 Tomcat 直接运行

The `run` profile adds an embedded Tomcat 9 (developer use only; not in the WAR). Start it from the project folder:
`run` profile 带有内嵌的 Tomcat 9（仅供开发使用，不会进入 WAR）。在项目目录执行：

```powershell
$cpFile = "$env:TEMP\cakeshop-cp.txt"
& $mvn -B -q -Prun dependency:build-classpath "-Dmdep.outputFile=$cpFile" '-Dmdep.includeScope=test'
& $mvn -B -q -Prun test-compile
$cp = 'target\test-classes;target\classes;' + (Get-Content $cpFile -Raw).Trim()
& "$env:JAVA_HOME\bin\java.exe" -cp $cp com.cakeshop.dev.DevServer      # Ctrl+C stops it
```

Open `http://localhost:8080/cakeshop/`. JSP changes show after a browser refresh; Java changes need `mvn -q compile` and a restart. Note the quotes around `-Dmdep.includeScope=test`: PowerShell splits the argument at the dot otherwise.
打开 `http://localhost:8080/cakeshop/`。改 JSP 后刷新浏览器即可；改 Java 需要 `mvn -q compile` 并重启。注意给 `-Dmdep.includeScope=test` 加引号，否则 PowerShell 会在点号处拆开参数。

## 5. Run the site / 运行网站

The project builds a WAR for Tomcat 9 (`javax.servlet`). Tomcat 10+ will NOT work (it uses `jakarta.*`).
项目生成给 Tomcat 9 用的 WAR（`javax.servlet`）；Tomcat 10 及以上不能用（它使用 `jakarta.*`）。

```powershell
& $mvn -B package -DskipTests      # creates target\cakeshop.war
```

Copy `target\cakeshop.war` into Tomcat 9's `webapps` folder, start Tomcat, open `http://localhost:8080/cakeshop/`.
把 `target\cakeshop.war` 放进 Tomcat 9 的 `webapps` 目录，启动后访问 `http://localhost:8080/cakeshop/`。

First admin: set `admin.init.password` (8+ characters) in `jdbc.properties` before the first start, sign in at `/cakeshop/admin/login` as `superadmin`, then delete that line.
第一个管理员：首次启动前在 `jdbc.properties` 设置 `admin.init.password`（8 位以上），用 `superadmin` 登录 `/cakeshop/admin/login`，之后删除该行。
