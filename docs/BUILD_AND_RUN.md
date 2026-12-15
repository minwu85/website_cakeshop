# Build, test and run / 构建、测试与运行 (Windows)

Verified on 2026-12-07: JDK 21 (Microsoft build), Maven 3.9.16, MySQL 8.0 (Windows service `MySQL80`).
已在 2026-12-07 验证：JDK 21、Maven 3.9.16、MySQL 8.0（Windows 服务 `MySQL80`）。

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
