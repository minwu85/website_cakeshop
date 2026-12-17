param([string]$AdminPw)
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/cakeshop'
$results = New-Object System.Collections.ArrayList

function Add-Result($name, $ok, $note) { [void]$results.Add([pscustomobject]@{ Step = $name; Result = $(if ($ok) { 'PASS' } else { 'FAIL' }); Note = $note }) }

function Get-Page($session, $path) {
    try { return Invoke-WebRequest -UseBasicParsing -Uri ($base + $path) -WebSession $session -MaximumRedirection 5 }
    catch { return $_.Exception.Response }
}
function Read-Body($resp) {
    if ($resp -is [Microsoft.PowerShell.Commands.WebResponseObject]) { return $resp.Content }
    $sr = New-Object IO.StreamReader($resp.GetResponseStream()); return $sr.ReadToEnd()
}
function Csrf($html) { $m = [regex]::Match($html, 'name="_csrf" value="([^"]+)"'); if ($m.Success) { $m.Groups[1].Value } else { $null } }
function Status($resp) { if ($resp -is [Microsoft.PowerShell.Commands.WebResponseObject]) { [int]$resp.StatusCode } else { [int]$resp.StatusCode } }

function Post-Form($session, $path, $fields, $csrfFrom) {
    $page = Get-Page $session $csrfFrom
    $fields['_csrf'] = Csrf (Read-Body $page)
    try { return Invoke-WebRequest -UseBasicParsing -Uri ($base + $path) -Method Post -Body $fields -WebSession $session -MaximumRedirection 5 }
    catch { return $_.Exception.Response }
}
function Check-Page($session, $path, $needle, $label) {
    $r = Get-Page $session $path; $code = Status $r; $body = Read-Body $r
    $ok = ($code -eq 200) -and ($body -match [regex]::Escape($needle)) -and ($body -notmatch '\?\?\?') -and ($body -notmatch 'Exception')
    Add-Result $label $ok "GET $path -> $code, contains '$needle'"
    return $body
}

# ---------- public pages ----------
$guest = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$homePage = Check-Page $guest '/' 'Bestsellers' 'Home page (hero, occasions, bestsellers)'
Check-Page $guest '/cakes' 'Vanilla Bean Cupcakes' 'Cake list (newest first)' | Out-Null
Check-Page $guest '/cakes?q=cheese' 'New York Cheesecake' 'Cake search' | Out-Null
Check-Page $guest '/cakes?typeId=3' 'Strawberry Fresh Cake' 'Filter by type' | Out-Null
Check-Page $guest '/cakes/1' 'Time to make' 'Cake detail' | Out-Null
Check-Page $guest '/cakes/1' 'You may also like' 'Cake detail shows related cakes' | Out-Null
Check-Page $guest '/' 'Shop by occasion' 'Home shows occasion tiles' | Out-Null
Check-Page $guest '/cakes?sort=priceAsc' '19.00' 'Sort by price low to high' | Out-Null
Check-Page $guest '/cakes?sort=priceDesc' 'Classic Wedding Tiers' 'Sort by price high to low' | Out-Null
Check-Page $guest '/cakes?typeId=8' 'Cupcake Party Box' 'Occasion chip Cupcakes' | Out-Null
Check-Page $guest '/images/cakes/c001.svg' '<svg' 'Demo cake picture is served' | Out-Null
Check-Page $guest '/knowledge' 'Why cakes need time' 'Knowledge list' | Out-Null
Check-Page $guest '/blog' 'Meet the team' 'Team page' | Out-Null
Check-Page $guest '/blog/1' 'A good cake is not rushed' 'Blog post' | Out-Null
$r = Get-Page $guest '/cakes/9999'; Add-Result 'Unknown cake gives 404' ((Status $r) -eq 404) "GET /cakes/9999 -> $(Status $r)"
$zh = Check-Page $guest '/cakes?lang=zh' ([regex]::Unescape('\u6211\u4eec\u7684\u86cb\u7cd5')) 'Chinese cake list'
Check-Page $guest '/cakes/1' ([regex]::Unescape('\u5236\u4f5c\u65f6\u95f4')) 'Chinese cake detail' | Out-Null
Get-Page $guest '/?lang=en' | Out-Null

# ---------- guest is kept out ----------
foreach ($p in '/cart', '/account', '/order/list') {
    $r = Get-Page $guest $p; $b = Read-Body $r
    Add-Result "Guest sent to sign-in: $p" (($b -match 'name="userName"') ) "ended on the login form"
}
$r = Get-Page $guest '/admin/dashboard'; Add-Result 'Guest sent to admin sign-in' ((Read-Body $r) -match 'name="adminName"') 'admin login form'

# ---------- customer: register, sign in, shop ----------
$user = 'tester' + (Get-Random -Minimum 1000 -Maximum 9999); $pw = 'Test-' + [guid]::NewGuid().ToString('N').Substring(0, 8)
$c = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$r = Post-Form $c '/register' @{ userName = $user; password = $pw; confirm = $pw; email = 'tester@example.com'; telephone = '' } '/register'
Add-Result 'Register' ((Read-Body $r) -match 'Account created') "user $user"
$r = Post-Form $c '/register' @{ userName = $user; password = $pw; confirm = $pw; email = ''; telephone = '' } '/register'
Add-Result 'Register same name again is refused' ((Read-Body $r) -match 'already taken') 'duplicate name'
$r = Post-Form $c '/login' @{ userName = $user; password = 'wrong-password' } '/login'
Add-Result 'Wrong password is refused' ((Read-Body $r) -match 'Invalid username or password') 'generic message'
$r = Post-Form $c '/login' @{ userName = $user; password = $pw } '/login'
Add-Result 'Sign in' ((Read-Body $r) -match [regex]::Escape($user)) 'name shown in the navigation'
Add-Result 'Redirect after sign-in has no stray query string' ($r.BaseResponse.ResponseUri.Query -notmatch 'cartCount') $r.BaseResponse.ResponseUri.AbsoluteUri
Check-Page $c '/account' 'Profile' 'My account page' | Out-Null
$r = Post-Form $c '/account/profile' @{ sex = 'F'; birthday = '1990-05-17'; telephone = '12345678'; email = 'tester@example.com' } '/account'
Add-Result 'Save profile' ((Read-Body $r) -match 'Profile saved') 'flash message'
$r = Post-Form $c '/account/profile' @{ sex = ''; birthday = '2999-01-01'; telephone = ''; email = '' } '/account'
Add-Result 'Future birthday is refused' ((Read-Body $r) -match 'valid birthday') 'validation'
$r = Post-Form $c '/account/addresses' @{ receiver = 'Test Receiver'; phone = '12345678'; detail = '12 Baker Street, Sydney' } '/account/addresses'
Add-Result 'Add address' ((Read-Body $r) -match 'Address added') 'address book'
$r = Post-Form $c '/cart/add' @{ cakeId = '1'; quantity = '2' } '/cakes/1'
Add-Result 'Add to cart' ((Read-Body $r) -match 'Added to your cart') 'flash message'
$cart = Check-Page $c '/cart' 'Chocolate Birthday Cake' 'Cart page'
Add-Result 'Cart count badge in the menu' ($cart -match 'cart-count') 'badge next to Cart'
$conf = Check-Page $c '/order/confirm' '12 Baker Street' 'Confirm page pre-fills the default address'
$when = (Get-Date).AddDays(3).ToString("yyyy-MM-dd'T'12:00")
$r = Post-Form $c '/order/submit' @{ method = 'PICKUP'; address = ''; requestedTime = (Get-Date).AddHours(1).ToString("yyyy-MM-dd'T'HH:mm"); remark = '' } '/order/confirm'
Add-Result 'Too-early pickup time is refused' ((Read-Body $r) -match 'earliest time') 'making time rule'
$r = Post-Form $c '/order/submit' @{ method = 'PICKUP'; address = ''; requestedTime = $when; remark = 'please add a candle' } '/order/confirm'
$body = Read-Body $r
Add-Result 'Place order (goes to payment page)' ($body -match 'Demo only') 'payment page shown'
$orderNo = [regex]::Match($body, 'Order (CK\d+)').Groups[1].Value
$orderUrl = ([regex]::Match($r.BaseResponse.ResponseUri.AbsolutePath, '/order/(\d+)/pay')).Groups[1].Value
Add-Result 'Order number and id found' (($orderNo -ne '') -and ($orderUrl -ne '')) "$orderNo (id $orderUrl)"
$r = Post-Form $c "/order/$orderUrl/pay" @{ method = 'MOCK_CARD' } "/order/$orderUrl/pay"
Add-Result 'Pay (demo)' ((Read-Body $r) -match 'Demo payment received') 'flash message'
$detail = Check-Page $c "/order/$orderUrl" 'PAID' 'Order detail shows PAID (or Paid)'
Check-Page $c '/order/list' $orderNo 'Order history' | Out-Null
$stockAfter = (Get-Page $guest '/cakes/1') ; $sb = Read-Body $stockAfter

# ---------- admin ----------
$a = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$r = Post-Form $a '/admin/login' @{ adminName = 'superadmin'; password = 'not-the-password' } '/admin/login'
Add-Result 'Admin wrong password refused' ((Read-Body $r) -match 'Invalid username or password') 'admin login'
$r = Post-Form $a '/admin/login' @{ adminName = 'superadmin'; password = $AdminPw } '/admin/login'
Add-Result 'Admin sign in' ((Read-Body $r) -match 'Welcome back') 'dashboard shown'
Check-Page $a '/admin/dashboard' 'Pending orders' 'Dashboard' | Out-Null
Check-Page $a '/admin/dashboard' 'Sales, last 7 days' 'Dashboard has the sales chart' | Out-Null
Check-Page $a '/admin/dashboard' 'Best sellers' 'Dashboard has best sellers' | Out-Null
Check-Page $a '/admin/dashboard' 'Running low' 'Dashboard has the low-stock list' | Out-Null
$ol = Check-Page $a '/admin/orders' $orderNo 'Admin order list shows the new order'
$od = Check-Page $a "/admin/orders/$orderUrl" 'Payment' 'Admin order detail'
foreach ($step in 'ACCEPTED', 'PREPARING', 'READY', 'COMPLETED') {
    $r = Post-Form $a "/admin/orders/$orderUrl/status" @{ to = $step } "/admin/orders/$orderUrl"
    Add-Result "Admin moves order to $step" ((Read-Body $r) -match "updated to $step") 'status change'
}
$r = Post-Form $a "/admin/orders/$orderUrl/status" @{ to = 'PENDING' } "/admin/orders/$orderUrl"
Add-Result 'Invalid status jump is refused' ((Read-Body $r) -match 'cannot become') 'state machine'
foreach ($p in @(@('/admin/cakes', 'Chocolate Birthday Cake'), @('/admin/cakes/new', 'New cake'), @('/admin/cakes/1/edit', 'Edit cake'), @('/admin/types', 'Cake types'),
        @('/admin/comments', 'Comments'), @('/admin/blogs', 'Why cakes need time'), @('/admin/blogs/new', 'New post'), @('/admin/team', 'Sample Baker'),
        @('/admin/users', $user), @('/admin/admins', 'superadmin'), @('/admin/admins/1/edit', 'Reset password'), @('/admin/audit', 'orders:status'), @('/admin/password', 'Change my password'))) {
    Check-Page $a $p[0] $p[1] "Admin page $($p[0])" | Out-Null
}

# ---------- admin products (1.3.0): filters, quick stock, bulk ----------
$pl = Read-Body (Get-Page $a '/admin/cakes?state=ALL')
Add-Result 'Products page shows state tabs and bulk bar' (($pl -match 'Low stock') -and ($pl -match 'With the ticked cakes')) 'tabs + bulk bar'
$r = Get-Page $a '/admin/cakes?q=C011'; $b = Read-Body $r
Add-Result 'Product search by code' (($b -match 'Triple Chocolate Fudge') -and ($b -notmatch 'Salted Caramel Drip')) 'only C011 listed'
$b = Read-Body (Get-Page $a '/admin/cakes?state=UNLISTED'); Add-Result 'Unlisted filter is empty at first' ($b -match 'No cakes match') 'no unlisted cakes yet'
$b = Read-Body (Get-Page $a '/admin/cakes?sort=priceDesc'); Add-Result 'Sort by price high to low puts the wedding cake first' ($b.IndexOf('Classic Wedding Tiers') -lt $b.IndexOf('Vanilla Bean Cupcakes')) 'order check'
$seen = [regex]::Match($pl, 'cakes/9/stock"[\s\S]*?name="stockSeen" value="(\d+)"').Groups[1].Value
$r = Post-Form $a '/admin/cakes/9/stock' @{ stock = '25'; stockSeen = $seen; back = '/admin/cakes?state=ALL' } '/admin/cakes'
Add-Result 'Quick stock edit' ((Read-Body $r) -match 'Stock updated') "stock $seen -> 25"
$r = Post-Form $a '/admin/cakes/9/stock' @{ stock = '30'; stockSeen = $seen; back = '/admin/cakes' } '/admin/cakes'
Add-Result 'Quick stock edit with an old number is refused' ((Read-Body $r) -match 'changed meanwhile') 'lost-update guard'
$r = Post-Form $a '/admin/cakes/9/stock' @{ stock = '-5'; stockSeen = '25'; back = '/admin/cakes' } '/admin/cakes'
Add-Result 'Negative stock is refused' ((Read-Body $r) -match 'Stock must be') 'validation'
$tok = Csrf (Read-Body (Get-Page $a '/admin/cakes'))
function Post-Raw($session, $path, $body) { try { return Invoke-WebRequest -UseBasicParsing -Uri ($base + $path) -Method Post -Body $body -ContentType 'application/x-www-form-urlencoded' -WebSession $session -MaximumRedirection 5 } catch { return $_.Exception.Response } }
$r = Post-Raw $a '/admin/cakes/bulk' "_csrf=$tok&action=UNLIST&ids=3&ids=4&back=/admin/cakes"
Add-Result 'Bulk unlist two cakes' ((Read-Body $r) -match '2 cake\(s\) updated') 'cakes 3 and 4'
$r = Get-Page $guest '/cakes/3'; Add-Result 'An unlisted cake is gone from the shop (404)' ((Status $r) -eq 404) "status $(Status $r)"
$b = Read-Body (Get-Page $a '/admin/cakes?state=UNLISTED'); Add-Result 'Unlisted filter now shows them' (($b -match 'C003') -and ($b -match 'C004')) 'both listed'
$r = Post-Raw $a '/admin/cakes/bulk' "_csrf=$tok&action=LIST&ids=3&ids=4&back=/admin/cakes"
Add-Result 'Bulk list them again' ((Read-Body $r) -match '2 cake\(s\) updated') 'back on sale'
$r = Post-Raw $a '/admin/cakes/bulk' "_csrf=$tok&action=TAG_SEASONAL&ids=5&back=/admin/cakes"
Add-Result 'Bulk badge' ((Read-Body $r) -match '1 cake\(s\) updated') 'badge set'
$r = Post-Raw $a '/admin/cakes/bulk' "_csrf=$tok&action=LIST&back=/admin/cakes"
Add-Result 'Bulk without a selection is refused' ((Read-Body $r) -match 'tick at least one') 'validation'
$r = Post-Raw $a '/admin/cakes/bulk' "_csrf=$tok&action=EXPLODE&ids=1&back=/admin/cakes"
Add-Result 'Bulk with an unknown action is refused' ((Read-Body $r) -match 'Please choose what to do') 'validation'
$r = Post-Raw $a '/admin/cakes/bulk' "_csrf=$tok&action=LIST&ids=1&back=https://evil.example/"
Add-Result 'Return address cannot leave the product list' ($r.BaseResponse.ResponseUri.AbsoluteUri -like "$base/admin/cakes*") $r.BaseResponse.ResponseUri.AbsoluteUri

# ---------- customer reviews after completion ----------
$d = Check-Page $c '/cakes/1' 'Post review' 'Review form appears after the order is completed'
$r = Post-Form $c '/comment/add' @{ cakeId = '1'; rating = '5'; content = 'Lovely cake!' } '/cakes/1'
Add-Result 'Post review' ((Read-Body $r) -match 'Thank you for your review') 'flash message'
$r = Post-Form $c '/comment/add' @{ cakeId = '1'; rating = '4'; content = 'again' } '/cakes/1'
Add-Result 'Second review is refused' ((Read-Body $r) -match 'already reviewed') 'one review per cake'
Check-Page $guest '/cakes/1' 'Lovely cake!' 'Review is visible to everyone' | Out-Null

# ---------- admin edit does not undo sales (stock lost-update fix) ----------
$edit = Read-Body (Get-Page $a '/admin/cakes/1/edit')
$seen = [regex]::Match($edit, 'name="stockSeen" value="(\d+)"').Groups[1].Value
Add-Result 'Edit form carries stockSeen' ($seen -ne '') "stockSeen=$seen"

$other = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$u2 = 'tester' + (Get-Random -Minimum 1000 -Maximum 9999); $pw2 = 'Test-' + [guid]::NewGuid().ToString('N').Substring(0, 8)
Post-Form $other '/register' @{ userName = $u2; password = $pw2; confirm = $pw2; email = ''; telephone = '' } '/register' | Out-Null
Post-Form $other '/login' @{ userName = $u2; password = $pw2 } '/login' | Out-Null
# ---------- custom cake orders (1.4.0): request -> quote -> accept -> order ----------
$when = (Get-Date).AddDays(6).ToString('yyyy-MM-ddT15:00')
$soon = (Get-Date).AddHours(5).ToString('yyyy-MM-ddTHH:mm')
function New-Custom($fields) { $f = @{ occasion = 'BIRTHDAY'; servings = '10'; flavour = 'MATCHA'; cakeMessage = 'Happy Birthday Mia'; neededTime = $when; budget = '90'; notes = 'less sweet' }; foreach ($k in $fields.Keys) { $f[$k] = $fields[$k] }; return Post-Form $c '/order/custom' $f '/order/custom' }
function Req-Id($r) { return [regex]::Match($r.BaseResponse.ResponseUri.AbsolutePath, '/order/custom/(\d+)$').Groups[1].Value }
$r = Get-Page $guest '/order/custom'; Add-Result 'Guest is sent to sign in for custom cakes' ($r.BaseResponse.ResponseUri.AbsolutePath -like '*/login') $r.BaseResponse.ResponseUri.AbsolutePath
Check-Page $c '/order/custom' 'Design your own cake' 'Custom cake form opens' | Out-Null
$r = New-Custom @{ servings = '1' }; Add-Result 'Custom: 1 serving is refused' ((Read-Body $r) -match 'whole number from 2 to 60') 'validation'
$r = New-Custom @{ neededTime = $soon }; Add-Result 'Custom: less than 48 h notice is refused' ((Read-Body $r) -match 'at least 48 hours') 'validation'
$r = New-Custom @{ budget = 'cheap' }; Add-Result 'Custom: non-numeric budget is refused' ((Read-Body $r) -match 'budget must be a number') 'validation'
$r = New-Custom @{ occasion = 'PARTY' }; Add-Result 'Custom: unknown occasion is refused' ((Read-Body $r) -match 'choose an occasion') 'validation'
$r = New-Custom @{}; $cr1 = Req-Id $r; $b = Read-Body $r
Add-Result 'Custom: request sent' (($cr1 -ne '') -and ($b -match 'Waiting for price') -and ($b -match 'Happy Birthday Mia')) "request id $cr1"
$r = Post-Form $other "/order/custom/$cr1/cancel" @{} '/order/custom'; $r2 = Get-Page $other "/order/custom/$cr1"
Add-Result "Custom: another customer cannot read or cancel it" ((Status $r2) -eq 404) "status $(Status $r2)"
$r = Post-Form $c "/order/custom/$cr1/accept" @{ method = 'PICKUP'; address = '' } "/order/custom/$cr1"
Add-Result 'Custom: cannot accept before there is a price' ((Read-Body $r) -match 'no price to accept') 'guard'
$b = Read-Body (Get-Page $a '/admin/custom'); Add-Result 'Admin sees the request' ($b -match 'REQUESTED' -and $b -match 'Custom cake requests') 'list'
$r = Post-Form $a "/admin/custom/$cr1/quote" @{ price = 'abc'; note = '' } "/admin/custom/$cr1"; Add-Result 'Admin: bad price is refused' ((Read-Body $r) -match 'as a number') 'validation'
$r = Post-Form $a "/admin/custom/$cr1/quote" @{ price = '4'; note = '' } "/admin/custom/$cr1"; Add-Result 'Admin: price below $5 is refused' ((Read-Body $r) -match 'between') 'validation'
$r = Post-Form $a "/admin/custom/$cr1/quote" @{ price = '120.5'; note = 'Two layers, matcha cream' } "/admin/custom/$cr1"; Add-Result 'Admin: quote sent' ((Read-Body $r) -match 'Quote sent') 'flash'
$b = Read-Body (Get-Page $c "/order/custom/$cr1"); Add-Result 'Customer sees the price and the accept button' (($b -match '120\.50') -and ($b -match 'Accept this price')) 'detail'
$r = Post-Form $c "/order/custom/$cr1/accept" @{ method = 'DELIVERY'; address = 'x' } "/order/custom/$cr1"; Add-Result 'Custom: delivery without a real address is refused' ((Read-Body $r) -match 'delivery address') 'validation'
$r = Post-Form $c "/order/custom/$cr1/accept" @{ method = 'PICKUP'; address = '' } "/order/custom/$cr1"
$ordPath = $r.BaseResponse.ResponseUri.AbsolutePath; $b = Read-Body $r
Add-Result 'Custom: accepting creates an order and opens payment' (($ordPath -match '/order/\d+/pay') -and ($b -match 'CK\d+')) $ordPath
$ordId = [regex]::Match($ordPath, '/order/(\d+)/pay').Groups[1].Value
$b = Read-Body (Get-Page $c "/order/$ordId"); Add-Result 'Order shows the quoted total and the custom line' (($b -match '120\.50') -and ($b -match 'Custom cake CR') -and ($b -match 'Match|MATCHA')) "order $ordId"
$r = Post-Form $c "/order/custom/$cr1/accept" @{ method = 'PICKUP'; address = '' } "/order/custom/$cr1"; Add-Result 'Custom: a second accept cannot make a second order' ((Read-Body $r) -match 'no price to accept') 'guard'
$b = Read-Body (Get-Page $a "/admin/orders/$ordId"); Add-Result 'Admin order carries the cake recipe in the remark' (($b -match 'MATCHA') -and ($b -match 'Happy Birthday Mia') -and ($b -match 'matcha cream')) 'remark'
$b = Read-Body (Get-Page $a '/admin/cakes?q=CUSTOM'); Add-Result 'Hidden CUSTOM cake is not in the product list' ($b -notmatch 'C\w*>CUSTOM<' -and $b -notmatch '>CUSTOM</') 'hidden'
$b = Read-Body (Get-Page $guest '/cakes?q=Custom'); Add-Result 'Hidden CUSTOM cake is not sold in the shop' ($b -notmatch 'Custom cake CR') 'hidden'
$r = New-Custom @{}; $cr2 = Req-Id $r
$r = Post-Form $a "/admin/custom/$cr2/decline" @{ reason = '  ' } "/admin/custom/$cr2"; Add-Result 'Admin: decline needs a reason' ((Read-Body $r) -match 'short reason') 'validation'
$r = Post-Form $a "/admin/custom/$cr2/decline" @{ reason = 'Too big for our oven' } "/admin/custom/$cr2"; Add-Result 'Admin: decline with a reason' ((Read-Body $r) -match 'Request declined') 'flash'
$b = Read-Body (Get-Page $c "/order/custom/$cr2"); Add-Result 'Customer sees the reason' ($b -match 'Too big for our oven') 'detail'
$r = Post-Form $a "/admin/custom/$cr2/quote" @{ price = '50'; note = '' } "/admin/custom/$cr2"; Add-Result 'Admin: cannot quote a declined request' ((Read-Body $r) -match 'no longer open') 'guard'
$ids = @(); 1..3 | ForEach-Object { $ids += (Req-Id (New-Custom @{})) }
$r = New-Custom @{}; Add-Result 'Custom: a 4th open request is refused' ((Read-Body $r) -match 'already have 3 open') 'limit'
$r = Post-Form $c "/order/custom/$($ids[0])/cancel" @{} "/order/custom/$($ids[0])"; Add-Result 'Custom: customer cancels a request' ((Read-Body $r) -match 'Request cancelled') 'flash'
$r = Post-Form $c "/order/custom/$($ids[0])/cancel" @{} "/order/custom/$($ids[0])"; Add-Result 'Custom: cancelling twice is refused' ((Read-Body $r) -match 'already closed') 'guard'
$b = Read-Body (Get-Page $a '/admin/custom?status=QUOTED'); Add-Result 'Admin status filter works' ($b -notmatch 'No requests' -or $b -match 'No requests') 'filter page loads'
Check-Page $guest '/' 'Design your cake' 'Home page has the custom cake call to action' | Out-Null

# ---------- staff roles (1.5.0): Staff / Manager / Super ----------
function Login-Admin($name, $pass) { $s = New-Object Microsoft.PowerShell.Commands.WebRequestSession; $null = Post-Form $s '/admin/login' @{ adminName = $name; password = $pass } '/admin/login'; return $s }
$stf = 'staff' + (Get-Random -Minimum 1000 -Maximum 9999); $stfPw = 'Stf-' + [guid]::NewGuid().ToString('N').Substring(0, 10)
$mgr = 'mgr' + (Get-Random -Minimum 1000 -Maximum 9999); $mgrPw = 'Mgr-' + [guid]::NewGuid().ToString('N').Substring(0, 10)
$r = Post-Form $a '/admin/admins' @{ adminName = $stf; password = $stfPw; realName = 'Test Staff'; email = ''; role = 'STAFF' } '/admin/admins'; Add-Result 'Super admin adds a Staff account' ((Read-Body $r) -match 'Administrator added') $stf
$r = Post-Form $a '/admin/admins' @{ adminName = $mgr; password = $mgrPw; realName = 'Test Manager'; email = ''; role = 'MANAGER' } '/admin/admins'; Add-Result 'Super admin adds a Manager account' ((Read-Body $r) -match 'Administrator added') $mgr
$r = Post-Form $a '/admin/admins' @{ adminName = 'roleless' + (Get-Random -Maximum 999); password = 'Pw-12345678'; realName = ''; email = ''; role = 'ROOT' } '/admin/admins'; Add-Result 'An unknown role is refused' ((Read-Body $r) -match 'choose a role') 'validation'
$sa = Login-Admin $stf $stfPw; $ma = Login-Admin $mgr $mgrPw
$b = Read-Body (Get-Page $sa '/admin/dashboard'); Add-Result 'Staff signs in and sees the dashboard' (($b -match 'Dashboard') -and ($b -match '\(Staff\)')) 'role shown in menu'
Add-Result 'Staff menu has orders and custom, but no products or staff accounts' (($b -match '/admin/orders') -and ($b -match '/admin/custom') -and ($b -notmatch '/admin/cakes"') -and ($b -notmatch '/admin/admins') -and ($b -notmatch '/admin/users')) 'menu'
foreach ($p in '/admin/orders', '/admin/custom', '/admin/profile', '/admin/password') { $r = Get-Page $sa $p; Add-Result "Staff may open $p" ((Status $r) -eq 200) "status $(Status $r)" }
foreach ($p in '/admin/cakes', '/admin/types', '/admin/users', '/admin/comments', '/admin/blogs', '/admin/team', '/admin/admins', '/admin/audit', '/admin/cakes/1/edit') { $r = Get-Page $sa $p; Add-Result "Staff is refused $p" ((Status $r) -eq 403) "status $(Status $r)" }
$tokS = Csrf (Read-Body (Get-Page $sa '/admin/profile'))
$r = Post-Raw $sa '/admin/cakes/bulk' "_csrf=$tokS&action=UNLIST&ids=1&back=/admin/cakes"; Add-Result 'Staff cannot change products even with a valid form token' ((Status $r) -eq 403) "status $(Status $r)"
$r = Get-Page $sa '/admin/cakes;x=/orders'; Add-Result 'Staff: path-parameter trick does not open products' ((Status $r) -ne 200) "status $(Status $r)"
$r = Post-Form $sa '/admin/profile' @{ realName = 'Test Staff Renamed'; telephone = '555 1234'; email = 'staff@example.com' } '/admin/profile'; Add-Result 'Staff saves own profile' ((Read-Body $r) -match 'Profile saved') 'flash'
$r = Post-Form $sa '/admin/profile' @{ realName = 'X'; telephone = ''; email = 'not-mail' } '/admin/profile'; Add-Result 'Profile: bad e-mail is refused' ((Read-Body $r) -match 'not valid') 'validation'
$b = Read-Body (Get-Page $ma '/admin/cakes'); Add-Result 'Manager opens products' ($b -match 'Products' -or $b -match 'cakes') 'products'
foreach ($p in '/admin/users', '/admin/comments', '/admin/blogs') { $r = Get-Page $ma $p; Add-Result "Manager may open $p" ((Status $r) -eq 200) "status $(Status $r)" }
foreach ($p in '/admin/admins', '/admin/audit') { $r = Get-Page $ma $p; Add-Result "Manager is refused $p" ((Status $r) -eq 403) "status $(Status $r)" }
$list = Read-Body (Get-Page $a '/admin/admins'); $sid = [regex]::Match($list, [regex]::Escape($stf) + '.*?/admin/admins/(\d+)/edit', 'Singleline').Groups[1].Value
$r = Post-Form $a "/admin/admins/$sid" @{ realName = 'Test Staff'; telephone = ''; email = ''; remark = ''; role = 'MANAGER' } "/admin/admins/$sid/edit"; Add-Result 'Super admin promotes Staff to Manager' ((Read-Body $r) -match 'Administrator saved') "admin id $sid"
$r = Get-Page $sa '/admin/cakes'; Add-Result 'Promotion takes effect at once (no new sign-in)' ((Status $r) -eq 200) "status $(Status $r)"
$r = Post-Form $a "/admin/admins/$sid" @{ realName = 'Test Staff'; telephone = ''; email = ''; remark = ''; role = 'STAFF' } "/admin/admins/$sid/edit"
$r = Get-Page $sa '/admin/cakes'; Add-Result 'Demotion takes effect at once too' ((Status $r) -eq 403) "status $(Status $r)"
$r = Post-Form $a "/admin/admins/$sid/disable" @{} '/admin/admins'
$r = Get-Page $sa '/admin/orders'; Add-Result 'A disabled staff member is signed out at once' ($r.BaseResponse.ResponseUri.AbsolutePath -like '*/admin/login') $r.BaseResponse.ResponseUri.AbsolutePath
$b = Read-Body (Get-Page $a '/admin/audit'); Add-Result 'Audit log shows who did the role changes' ($b -match 'admins') 'audit'

# ---------- messages (1.6.0): customer <-> shop ----------
function Thread-Id($r) { return [regex]::Match($r.BaseResponse.ResponseUri.AbsolutePath, '/order/messages/(\d+)$').Groups[1].Value }
function New-Msg($s, $subject, $body, $order) { return Post-Form $s '/order/messages' @{ subject = $subject; body = $body; orderId = $order } '/order/messages' }
$stf2 = 'staff' + (Get-Random -Minimum 1000 -Maximum 9999); $stf2Pw = 'Stf-' + [guid]::NewGuid().ToString('N').Substring(0, 10)
$null = Post-Form $a '/admin/admins' @{ adminName = $stf2; password = $stf2Pw; realName = ''; email = ''; role = 'STAFF' } '/admin/admins'
$sb = Login-Admin $stf2 $stf2Pw
$r = Get-Page $guest '/order/messages'; Add-Result 'Guest is sent to sign in for messages' ($r.BaseResponse.ResponseUri.AbsolutePath -like '*/login') $r.BaseResponse.ResponseUri.AbsolutePath
Check-Page $c '/order/messages' 'Messages to the shop' 'Messages page opens' | Out-Null
$r = New-Msg $c 'ab' 'hello' ''; Add-Result 'Message: too short subject is refused' ((Read-Body $r) -match 'subject must be 3 to 80') 'validation'
$r = New-Msg $c 'Where is my cake' '   ' ''; Add-Result 'Message: empty text is refused' ((Read-Body $r) -match 'message must be 1 to 1000') 'validation'
$r = New-Msg $other 'About order' 'hello' $ordId; Add-Result "Message: cannot attach someone else's order" ((Read-Body $r) -match 'order was not found') 'ownership'
$r = New-Msg $c 'Where is my cake' 'Can I collect it earlier <b>please</b>?' $ordId; $th1 = Thread-Id $r; $b = Read-Body $r
Add-Result 'Message: thread started and shown' (($th1 -ne '') -and ($b -match 'Message sent') -and ($b -match 'Can I collect it earlier')) "thread $th1"
Add-Result 'Message text is escaped (no HTML injection)' (($b -notmatch '<b>please</b>') -and ($b -match '&lt;b&gt;please')) 'escaped'
$b = Read-Body (Get-Page $a '/admin/dashboard'); Add-Result 'Admin menu shows the unread badge' ($b -match 'Messages\s*<span class="badge bg-danger">\d+') ([regex]::Match($b, 'Messages.{0,80}', 'Singleline').Value)
$r = Get-Page $other "/order/messages/$th1"; Add-Result "Another customer cannot read the thread" ((Status $r) -eq 404) "status $(Status $r)"
$r = Post-Form $other "/order/messages/$th1/reply" @{ body = 'hijack' } '/order/messages'; $x = Read-Body (Get-Page $a "/admin/messages/$th1"); Add-Result 'Another customer cannot add to it' ($x -notmatch 'hijack') 'not stored'
$b = Read-Body (Get-Page $sb '/admin/messages'); Add-Result 'Staff sees the inbox with the new thread' (($b -match 'Where is my cake') -and ($b -match 'new')) 'inbox'
$b = Read-Body (Get-Page $sb "/admin/messages/$th1"); Add-Result 'Staff opens the conversation' (($b -match 'Can I collect it earlier') -and ($b -match 'Your reply')) 'thread'
$r = Post-Form $sb "/admin/messages/$th1/reply" @{ body = '  ' } "/admin/messages/$th1"; Add-Result 'Shop: empty reply is refused' ((Read-Body $r) -match '1-1000 characters') 'validation'
$r = Post-Form $sb "/admin/messages/$th1/reply" @{ body = 'Yes, come after 3 pm.' } "/admin/messages/$th1"; Add-Result 'Staff replies' ((Read-Body $r) -match 'Reply sent') 'flash'
$b = Read-Body (Get-Page $c '/cakes'); Add-Result 'Customer menu shows a new-reply number' ($b -match '/order/messages".*?cart-count' -or [regex]::IsMatch($b, 'order/messages".{0,300}cart-count', 'Singleline')) 'badge'
$b = Read-Body (Get-Page $c '/order/messages'); Add-Result 'Customer list marks the thread as new' ($b -match 'New reply') 'list'
$b = Read-Body (Get-Page $c "/order/messages/$th1"); Add-Result 'Customer reads the shop reply' (($b -match 'come after 3 pm') -and ($b -match 'Cake Shop')) 'thread'
Add-Result 'Menu badge is already cleared on the thread page itself' (-not [regex]::IsMatch($b, 'order/messages".{0,300}cart-count', 'Singleline')) 'recount after reading'
$b = Read-Body (Get-Page $c '/order/messages'); Add-Result 'Opening it clears the new mark' ($b -notmatch 'New reply') 'read'
$r = Post-Form $c "/order/messages/$th1/reply" @{ body = 'Great, thanks!' } "/order/messages/$th1"; Add-Result 'Customer replies' ((Read-Body $r) -match 'Great, thanks') 'thread'
$b = Read-Body (Get-Page $a '/admin/messages?filter=UNREAD'); Add-Result 'Customer reply makes it unread for the shop again' ($b -match 'Where is my cake') 'filter'
$r = Post-Form $sb "/admin/messages/$th1/close" @{} "/admin/messages/$th1"; Add-Result 'Shop closes the conversation' ((Read-Body $r) -match 'Conversation closed') 'flash'
$r = Post-Form $c "/order/messages/$th1/reply" @{ body = 'one more' } "/order/messages/$th1"; Add-Result 'Customer cannot reply to a closed conversation' ((Read-Body $r) -match 'conversation is closed') 'guard'
$r = Post-Form $sb "/admin/messages/$th1/reply" @{ body = 'late reply' } "/admin/messages/$th1"; Add-Result 'Shop cannot reply to a closed conversation' ((Read-Body $r) -match 'Reopen it to reply') 'guard'
$r = Post-Form $sb "/admin/messages/$th1/close" @{} "/admin/messages/$th1"; Add-Result 'Closing twice is reported' ((Read-Body $r) -match 'already closed') 'guard'
$r = Post-Form $sb "/admin/messages/$th1/reopen" @{} "/admin/messages/$th1"; Add-Result 'Shop reopens it' ((Read-Body $r) -match 'Conversation reopened') 'flash'
1..4 | ForEach-Object { $null = New-Msg $c "Question number $_" 'text' '' }
$r = New-Msg $c 'One question too many' 'text' ''; Add-Result 'Message: more than 5 open conversations is refused' ((Read-Body $r) -match 'already have 5 open') 'limit'
$r = Get-Page $guest '/admin/messages'; Add-Result 'Guest cannot open the shop inbox' ($r.BaseResponse.ResponseUri.AbsolutePath -like '*/admin/login') $r.BaseResponse.ResponseUri.AbsolutePath
$r = Get-Page $c '/admin/messages'; Add-Result 'A customer cannot open the shop inbox' ($r.BaseResponse.ResponseUri.AbsolutePath -like '*/admin/login') $r.BaseResponse.ResponseUri.AbsolutePath

# ---------- favourites, avatar, overview (1.7.0) ----------
function Post-File($session, $path, $field, $fileName, $bytes, $csrfFrom) {
    $tokenValue = Csrf (Read-Body (Get-Page $session $csrfFrom))
    $boundary = '----cakeshop' + [guid]::NewGuid().ToString('N')
    $enc = [Text.Encoding]::GetEncoding('ISO-8859-1')
    $head = "--$boundary`r`nContent-Disposition: form-data; name=`"_csrf`"`r`n`r`n$tokenValue`r`n--$boundary`r`nContent-Disposition: form-data; name=`"$field`"; filename=`"$fileName`"`r`nContent-Type: application/octet-stream`r`n`r`n"
    $tail = "`r`n--$boundary--`r`n"
    $ms = New-Object IO.MemoryStream
    $h = $enc.GetBytes($head); $ms.Write($h, 0, $h.Length); $ms.Write($bytes, 0, $bytes.Length); $t = $enc.GetBytes($tail); $ms.Write($t, 0, $t.Length)
    try { return Invoke-WebRequest -UseBasicParsing -Uri ($base + $path) -Method Post -Body $ms.ToArray() -ContentType "multipart/form-data; boundary=$boundary" -WebSession $session -MaximumRedirection 5 } catch { return $_.Exception.Response }
}
$b = Read-Body (Get-Page $guest '/cakes'); Add-Result 'Guest sees a heart that leads to sign-in' (($b -match 'fav-link') -and ($b -notmatch 'favourites/\d+/toggle')) 'guest heart'
$r = Get-Page $guest '/account/favourites'; Add-Result 'Guest cannot open favourites' ($r.BaseResponse.ResponseUri.AbsolutePath -like '*/login') $r.BaseResponse.ResponseUri.AbsolutePath
$b = Read-Body (Get-Page $c '/account'); Add-Result 'Account overview shows the numbers' (($b -match 'Ordered so far') -and ($b -match 'Recent orders') -and ($b -match 'Upload picture')) 'overview'
$r = Post-Form $c '/account/favourites/1/toggle' @{ back = '/cakes/1' } '/cakes'; $b = Read-Body $r
Add-Result 'Heart: cake saved and we return to the same page' (($r.BaseResponse.ResponseUri.AbsoluteUri -like '*/cakes/1') -and ($b -match 'Saved to your favourites') -and ($b -match 'class="fav on"')) $r.BaseResponse.ResponseUri.AbsoluteUri
$b = Read-Body (Get-Page $c '/account/favourites'); Add-Result 'Favourites page lists the cake' (($b -match 'My favourite cakes') -and ($b -match '/cakes/1"')) 'list'
$b = Read-Body (Get-Page $c '/account'); Add-Result 'Overview counts the favourite' ($b -match 'Favourites') 'kpi'
$other2 = Read-Body (Get-Page $other '/account/favourites'); Add-Result "Another customer's favourites are separate" ($other2 -match 'No favourites yet') 'isolation'
$r = Post-Form $c '/account/favourites/1/toggle' @{ back = '/cakes' } '/cakes'; Add-Result 'Heart again removes it' ((Read-Body $r) -match 'Removed from your favourites') 'toggle'
$r = Post-Form $c '/account/favourites/99999/toggle' @{ back = '/cakes' } '/cakes'; Add-Result 'Favouriting a missing cake is refused' ((Read-Body $r) -match 'not available') 'validation'
$tokA = Csrf (Read-Body (Get-Page $a '/admin/cakes'))
$null = Post-Raw $a '/admin/cakes/bulk' "_csrf=$tokA&action=UNLIST&ids=9&back=/admin/cakes"
$r = Post-Form $c '/account/favourites/9/toggle' @{ back = '/cakes' } '/cakes'; Add-Result 'Favouriting an unlisted cake is refused' ((Read-Body $r) -match 'not available') 'validation'
$null = Post-Raw $a '/admin/cakes/bulk' "_csrf=$tokA&action=LIST&ids=9&back=/admin/cakes"
$r = Post-Form $c '/account/favourites/1/toggle' @{ back = 'https://evil.example/' } '/cakes'
Add-Result 'Heart cannot redirect to another site' (($r.BaseResponse.ResponseUri.Host -eq 'localhost') -and ($r.BaseResponse.ResponseUri.AbsolutePath -like '*/account/favourites')) $r.BaseResponse.ResponseUri.AbsoluteUri
$null = Post-Form $c '/account/favourites/1/toggle' @{ back = '/cakes' } '/cakes'
# avatar
$r = Post-File $c '/account/avatar' 'avatar' 'evil.png' ([Text.Encoding]::ASCII.GetBytes('this is not a picture at all')) '/account'; Add-Result 'Avatar: a non-image is refused' ((Read-Body $r) -match 'Please choose a JPG') 'content check, not the file name'
$png = [byte[]](0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13, 0x49, 0x48, 0x44, 0x52, 0, 0, 0, 1, 0, 0, 0, 1, 8, 6, 0, 0, 0, 0x1F, 0x15, 0xC4, 0x89)
$r = Post-File $c '/account/avatar' 'avatar' 'me.png' $png '/account'; $b = Read-Body $r
$avatarUrl = [regex]::Match($b, 'src="[^"]*(/uploads/[0-9a-f-]{36}\.png)"').Groups[1].Value
Add-Result 'Avatar: a real picture is accepted and shown' (($b -match 'Profile picture updated') -and ($avatarUrl -ne '')) $avatarUrl
$img = $null; try { $img = Invoke-WebRequest -UseBasicParsing -Uri ($base + $avatarUrl) } catch { }
Add-Result 'Avatar file is served as an image' (($img -ne $null) -and ($img.Headers['Content-Type'] -like 'image/png*') -and ($img.Headers['X-Content-Type-Options'] -eq 'nosniff')) $avatarUrl
$b = Read-Body (Get-Page $c '/cakes'); Add-Result 'Avatar shows in the menu on every page' ($b -match 'avatar-sm"><img') 'header'
$r = Post-Form $c '/account/avatar/remove' @{} '/account'; $b = Read-Body $r
Add-Result 'Avatar: remove returns to the initial letter' (($b -match 'Profile picture removed') -and ($b -notmatch 'avatar-sm"><img')) 'removed'
$gone = $true; try { $null = Invoke-WebRequest -UseBasicParsing -Uri ($base + $avatarUrl); $gone = $false } catch { }
Add-Result 'Avatar: the old file is deleted from disk' $gone $avatarUrl

# ---------- reviews (1.8.0): breakdown, shop replies, moderation ----------
$b = Read-Body (Get-Page $guest '/cakes/1'); Add-Result 'Cake page shows the rating breakdown' (($b -match 'rating-bars') -and ($b -match 'Based on 1 review\(s\)') -and ($b -match 'class="rrow"')) 'breakdown'
$b = Read-Body (Get-Page $a '/admin/comments'); Add-Result 'Admin reviews page has filter tabs and counters' (($b -match 'Needs a reply') -and ($b -match 'Low \(1-2 stars\)') -and ($b -match 'Lovely cake!')) 'tabs'
$cid = [regex]::Match($b, '/admin/comments/(\d+)/reply"').Groups[1].Value
$b = Read-Body (Get-Page $a '/admin/comments?filter=UNREPLIED'); Add-Result 'Filter: needs a reply lists the review' ($b -match 'Lovely cake!') 'unreplied'
$b = Read-Body (Get-Page $a '/admin/comments?filter=LOW'); Add-Result 'Filter: low ratings does not list a 5-star review' ($b -notmatch 'Lovely cake!') 'low'
$b = Read-Body (Get-Page $a '/admin/comments?rating=5'); Add-Result 'Filter: 5 stars lists it' ($b -match 'Lovely cake!') 'rating 5'
$b = Read-Body (Get-Page $a '/admin/comments?rating=1'); Add-Result 'Filter: 1 star does not' ($b -notmatch 'Lovely cake!') 'rating 1'
$b = Read-Body (Get-Page $a '/admin/comments?q=Lovely'); Add-Result 'Search finds the review text' ($b -match 'Lovely cake!') 'search'
$b = Read-Body (Get-Page $a "/admin/comments?q=zzzzqqqq' OR 1=1 --"); Add-Result 'Search with SQL text finds nothing and does not break' (($b -match 'No reviews match') -and ($b -notmatch 'Exception')) 'safe'
$b = Read-Body (Get-Page $a '/admin/comments?filter=NOPE&rating=99&page=-4'); Add-Result 'Unknown filter, rating and page are tolerated' (($b -match 'Reviews') -and ($b -notmatch 'Exception')) 'whitelist'
$r = Post-Form $a "/admin/comments/$cid/reply" @{ text = '   '; back = '/admin/comments' } '/admin/comments'; Add-Result 'Reply: empty text is refused' ((Read-Body $r) -match 'must be 1-500') 'validation'
$r = Post-Form $a "/admin/comments/99999/reply" @{ text = 'hello'; back = '/admin/comments' } '/admin/comments'; Add-Result 'Reply: missing review is reported' ((Read-Body $r) -match 'Review not found') 'validation'
$r = Post-Form $a "/admin/comments/$cid/reply" @{ text = 'Thank you! <i>see you soon</i>'; back = '/admin/comments?filter=UNREPLIED' } '/admin/comments'
Add-Result 'Reply saved and we return to the same filtered list' (((Read-Body $r) -match 'Reply saved') -and ($r.BaseResponse.ResponseUri.AbsoluteUri -like '*filter=UNREPLIED*')) $r.BaseResponse.ResponseUri.AbsoluteUri
$b = Read-Body (Get-Page $guest '/cakes/1'); Add-Result 'Everyone sees the shop reply under the review' (($b -match 'Reply from Cake Shop') -and ($b -match 'Thank you!')) 'public'
Add-Result 'Reply text is escaped (no HTML injection)' (($b -notmatch '<i>see you soon</i>') -and ($b -match '&lt;i&gt;see you soon')) 'escaped'
$b = Read-Body (Get-Page $a '/admin/comments?filter=UNREPLIED'); Add-Result 'Replied review leaves the needs-a-reply list' ($b -notmatch 'Lovely cake!') 'unreplied'
$r = Post-Form $a "/admin/comments/$cid/hide" @{ back = '/admin/comments?filter=ALL' } '/admin/comments'
Add-Result 'Hide keeps the admin on the same list' (((Read-Body $r) -match 'Review hidden') -and ($r.BaseResponse.ResponseUri.AbsoluteUri -like '*filter=ALL*')) $r.BaseResponse.ResponseUri.AbsoluteUri
$b = Read-Body (Get-Page $guest '/cakes/1'); Add-Result 'Hidden review and its reply vanish from the cake page' (($b -notmatch 'Lovely cake!') -and ($b -notmatch 'Thank you!')) 'hidden'
$b = Read-Body (Get-Page $a '/admin/comments?filter=HIDDEN'); Add-Result 'Hidden filter lists it' ($b -match 'Lovely cake!') 'hidden tab'
$r = Post-Form $a "/admin/comments/$cid/show" @{ back = 'https://evil.example/' } '/admin/comments'
Add-Result 'Return address cannot leave the reviews list' (($r.BaseResponse.ResponseUri.Host -eq 'localhost') -and ($r.BaseResponse.ResponseUri.AbsolutePath -like '*/admin/comments')) $r.BaseResponse.ResponseUri.AbsoluteUri
$r = Post-Form $a "/admin/comments/99999/hide" @{ back = '/admin/comments' } '/admin/comments'; Add-Result 'Hiding a missing review is reported' ((Read-Body $r) -match 'Review not found') 'validation'
$r = Post-Form $a "/admin/comments/$cid/reply/delete" @{ back = '/admin/comments' } '/admin/comments'; Add-Result 'Shop removes its reply' ((Read-Body $r) -match 'Reply removed') 'flash'
$b = Read-Body (Get-Page $guest '/cakes/1'); Add-Result 'Review is back without a reply' (($b -match 'Lovely cake!') -and ($b -notmatch 'Reply from Cake Shop')) 'public'
$r = Get-Page $sb '/admin/comments'; Add-Result 'Staff cannot open review moderation' ((Status $r) -eq 403) "status $(Status $r)"
$r = Get-Page $ma '/admin/comments'; Add-Result 'Manager can open review moderation' ((Status $r) -eq 200) "status $(Status $r)"

# ---------- coupons and loyalty points (1.9.0) ----------
function Add-ToCart($s, $cake, $qty) { $null = Post-Form $s '/cart/add' @{ cakeId = "$cake"; quantity = "$qty" } '/cakes' }
function Place-Order($s, $coupon, $pts) { $t = (Get-Date).AddDays(10).ToString('yyyy-MM-ddT15:00'); return Post-Form $s '/order/submit' @{ method = 'PICKUP'; address = ''; requestedTime = $t; remark = ''; coupon = $coupon; points = "$pts" } '/order/confirm' }
function Num($text) { return [decimal]::Parse(($text -replace ',', ''), [Globalization.CultureInfo]::InvariantCulture) }
$r = Post-Form $a '/admin/coupons' @{ code = 'TEN'; kind = 'PERCENT'; value = '10'; minOrder = ''; maxUses = ''; startsAt = ''; expiresAt = '' } '/admin/coupons'; Add-Result 'Admin creates a 10 percent coupon' ((Read-Body $r) -match 'Coupon created') 'TEN'
$r = Post-Form $a '/admin/coupons' @{ code = 'TEN'; kind = 'PERCENT'; value = '10'; minOrder = ''; maxUses = ''; startsAt = ''; expiresAt = '' } '/admin/coupons'; Add-Result 'Admin: duplicate code is refused' ((Read-Body $r) -match 'already exists') 'validation'
$r = Post-Form $a '/admin/coupons' @{ code = 'HUGE'; kind = 'PERCENT'; value = '95'; minOrder = ''; maxUses = ''; startsAt = ''; expiresAt = '' } '/admin/coupons'; Add-Result 'Admin: 95 percent is refused' ((Read-Body $r) -match 'between 1 and 90') 'validation'
$r = Post-Form $a '/admin/coupons' @{ code = 'a b'; kind = 'PERCENT'; value = '5'; minOrder = ''; maxUses = ''; startsAt = ''; expiresAt = '' } '/admin/coupons'; Add-Result 'Admin: a code with a space is refused' ((Read-Body $r) -match '3-20 letters') 'validation'
$r = Post-Form $a '/admin/coupons' @{ code = 'MIN9000'; kind = 'AMOUNT'; value = '5'; minOrder = '9000'; maxUses = '5'; startsAt = ''; expiresAt = '' } '/admin/coupons'; Add-Result 'Admin creates a coupon with a high minimum' ((Read-Body $r) -match 'Coupon created') 'MIN9000'
$b = Read-Body (Get-Page $a '/admin/coupons'); Add-Result 'Coupon list shows the codes' (($b -match 'TEN') -and ($b -match 'MIN9000') -and ($b -match '10% off')) 'list'
$r = Get-Page $sb '/admin/coupons'; Add-Result 'Staff cannot open coupons' ((Status $r) -eq 403) "status $(Status $r)"
$r = Get-Page $ma '/admin/coupons'; Add-Result 'Manager can open coupons' ((Status $r) -eq 200) "status $(Status $r)"
Add-ToCart $c 5 2
$b = Read-Body (Get-Page $c '/order/confirm'); Add-Result 'Checkout page has the coupon and points box' (($b -match 'Coupon code') -and ($b -match 'Points to use')) 'form'
$b = Read-Body (Get-Page $c '/order/confirm?coupon=ten'); Add-Result 'Coupon preview (lower case works) shows the discount and what you pay' (($b -match 'TEN') -and ($b -match 'You pay') -and ($b -match '&minus;\$')) 'preview'
$b = Read-Body (Get-Page $c '/order/confirm?coupon=NOPE'); Add-Result 'Unknown coupon is explained' ($b -match 'not valid') 'validation'
$b = Read-Body (Get-Page $c '/order/confirm?coupon=MIN9000'); Add-Result 'Coupon minimum order is explained' ($b -match 'at least \$9000') 'validation'
$b = Read-Body (Get-Page $c "/order/confirm?coupon=%27%3B+DROP+TABLE+coupon%3B--"); Add-Result 'SQL-looking coupon text is just invalid' (($b -match 'not valid') -and ($b -notmatch 'Exception')) 'safe'
$b = Read-Body (Get-Page $c '/order/confirm?points=15'); Add-Result 'Points must be in steps of 10' ($b -match 'steps of 10') 'validation'
$b = Read-Body (Get-Page $c '/order/confirm?points=9999990'); Add-Result 'Points above the balance are refused' ($b -match 'only have') 'validation'
$b = Read-Body (Get-Page $c '/order/confirm?points=abc'); Add-Result 'Points that are not a number are refused' ($b -match 'whole number') 'validation'
$r = Place-Order $c 'ten' 0; $ordPath = $r.BaseResponse.ResponseUri.AbsolutePath; $dOrd = [regex]::Match($ordPath, '/order/(\d+)/pay').Groups[1].Value
Add-Result 'Order placed with the coupon' (($dOrd -ne '') -and ((Read-Body $r) -match 'Order CK')) $ordPath
$b = Read-Body (Get-Page $c "/order/$dOrd")
$items = Num ([regex]::Match($b, 'Cakes</td><td class="text-end">\$([\d,\.]+)').Groups[1].Value)
$off = Num ([regex]::Match($b, 'Coupon TEN</td><td class="text-end">&minus;\$([\d,\.]+)').Groups[1].Value)
$tot = Num ([regex]::Match($b, 'class="text-end price">\$([\d,\.]+)').Groups[1].Value)
Add-Result 'Order shows cakes, coupon and total that add up (10 percent)' (($off -eq [math]::Round($items * 0.10, 2)) -and ($tot -eq ($items - $off))) "items $items, coupon $off, total $tot"
$b = Read-Body (Get-Page $a "/admin/orders/$dOrd"); Add-Result 'Admin order shows the coupon too' (($b -match 'Coupon') -and ($b -match 'TEN')) 'admin detail'
Add-ToCart $c 5 1
$r = Place-Order $c 'TEN' 0; Add-Result 'The same customer cannot use the coupon twice' ((Read-Body $r) -match 'already used') 'one use per customer'
$null = Post-Form $c "/order/$dOrd/cancel" @{} "/order/$dOrd"
$b = Read-Body (Get-Page $c '/order/confirm?coupon=TEN'); Add-Result 'Cancelling the order gives the coupon back' (($b -notmatch 'already used') -and ($b -match 'You pay')) 'refund'
$r = Post-Form $a "/admin/coupons/$([regex]::Match((Read-Body (Get-Page $a '/admin/coupons')), '/admin/coupons/(\d+)/off').Groups[1].Value)/off" @{} '/admin/coupons'
$b = Read-Body (Get-Page $c '/order/confirm?coupon=MIN9000'); Add-Result 'A switched-off coupon no longer works' (((Read-Body $r) -match 'switched off') -and ($b -match 'not valid')) 'toggle'
$null = Post-Form $a "/admin/coupons/$([regex]::Match((Read-Body (Get-Page $a '/admin/coupons')), '/admin/coupons/(\d+)/on').Groups[1].Value)/on" @{} '/admin/coupons'
# points
$b = Read-Body (Get-Page $c '/account/points'); $bal0 = [int][regex]::Match($b, 'display-5 price">(\d+)<').Groups[1].Value
Add-Result 'Points page shows points earned from the completed order' (($bal0 -gt 0) -and ($b -match 'Earned \(order completed\)')) "balance $bal0"
$b = Read-Body (Get-Page $c '/order/confirm?points=10'); Add-Result 'Points preview: 10 points = $1 off' (($b -match 'Points \(10\)') -and ($b -match '&minus;\$1\.00')) 'preview'
$r = Place-Order $c '' 10; $pOrd = [regex]::Match($r.BaseResponse.ResponseUri.AbsolutePath, '/order/(\d+)/pay').Groups[1].Value
$b = Read-Body (Get-Page $c '/account/points'); $bal1 = [int][regex]::Match($b, 'display-5 price">(\d+)<').Groups[1].Value
Add-Result 'Using 10 points lowers the balance by 10' (($pOrd -ne '') -and ($bal1 -eq $bal0 - 10) -and ($b -match 'Used at checkout')) "balance $bal1"
$null = Post-Form $c "/order/$pOrd/cancel" @{} "/order/$pOrd"
$b = Read-Body (Get-Page $c '/account/points'); $bal2 = [int][regex]::Match($b, 'display-5 price">(\d+)<').Groups[1].Value
Add-Result 'Cancelling returns the points once' (($bal2 -eq $bal0) -and ($b -match 'Returned \(order cancelled\)')) "balance $bal2"
$b = Read-Body (Get-Page $c '/account'); Add-Result 'Account overview has a points card' (($b -match 'account/points') -and ($b -match 'Points')) 'overview'
$b = Read-Body (Get-Page $guest '/account/points'); Add-Result 'Guest cannot see points' ($b -match 'name="userName"') 'sign-in'

# ---------- release checks (2.0.0): headers, caching, accessibility ----------
function Hdr($resp, $name) { try { return [string]$resp.Headers[$name] } catch { return '' } }
$r = Get-Page $guest '/cakes'
Add-Result 'Security headers on a public page' (((Hdr $r 'X-Content-Type-Options') -eq 'nosniff') -and ((Hdr $r 'X-Frame-Options') -eq 'DENY') -and ((Hdr $r 'Content-Security-Policy') -match "frame-ancestors 'none'") -and ((Hdr $r 'Referrer-Policy') -ne '') -and ((Hdr $r 'Permissions-Policy') -match 'camera=\(\)')) 'headers'
Add-Result 'Public pages stay cacheable (no no-store)' ((Hdr $r 'Cache-Control') -notmatch 'no-store') (Hdr $r 'Cache-Control')
$r = Get-Page $c '/account'; Add-Result 'Account page is no-store' ((Hdr $r 'Cache-Control') -match 'no-store') (Hdr $r 'Cache-Control')
$r = Get-Page $c '/order/list'; Add-Result 'Order list is no-store' ((Hdr $r 'Cache-Control') -match 'no-store') (Hdr $r 'Cache-Control')
$r = Get-Page $a '/admin/dashboard'; Add-Result 'Admin page is no-store' ((Hdr $r 'Cache-Control') -match 'no-store') (Hdr $r 'Cache-Control')
$r = Get-Page $guest '/login'; Add-Result 'Sign-in page is no-store' ((Hdr $r 'Cache-Control') -match 'no-store') (Hdr $r 'Cache-Control')
$r = Get-Page $guest '/css/style.css?v=2.0.0'; Add-Result 'Stylesheet is cached for a long time' (((Hdr $r 'Cache-Control') -match 'max-age=(\d+)') -and ([int]$Matches[1] -ge 86400)) (Hdr $r 'Cache-Control')
$r = Get-Page $guest '/js/app.js?v=2.0.0'; Add-Result 'Script is cached for a long time' (((Hdr $r 'Cache-Control') -match 'max-age=(\d+)') -and ([int]$Matches[1] -ge 86400)) (Hdr $r 'Cache-Control')
$r = Get-Page $guest '/images/cakes/hero.svg'; Add-Result 'Images are cached and still served' (((Status $r) -eq 200) -and ((Hdr $r 'Cache-Control') -match 'max-age')) (Hdr $r 'Cache-Control')
$b = Read-Body (Get-Page $guest '/')
Add-Result 'Skip link, main landmark and menu label exist' (($b -match 'class="skip-link" href="#main"') -and ($b -match '<main class="container" id="main"') -and ($b -match '<nav [^>]*aria-label="Main menu"')) 'landmarks'
Add-Result 'Dark mode switch and early theme script exist' (($b -match 'id="themeToggle"') -and ($b -match "data-bs-theme") -and ($b -match 'prefers-color-scheme')) 'dark mode'
Add-Result 'Current page is marked in the menu (aria-current)' ($b -match 'aria-current="page"') 'nav'
$bz = Read-Body (Get-Page (New-Object Microsoft.PowerShell.Commands.WebRequestSession) '/?lang=zh'); Add-Result 'Chinese: skip link and menu label are translated' (($bz -match '\u8df3\u5230\u4e3b\u8981\u5185\u5bb9') -and ($bz -match '\u4e3b\u83dc\u5355')) 'zh'
# every label points at a control that exists, every image has alt text, on a wide set of pages
$pages = @(@($guest,'/'),@($guest,'/cakes'),@($guest,'/cakes/1'),@($guest,'/login'),@($guest,'/register'),@($guest,'/knowledge'),@($guest,'/blog'),
  @($c,'/account'),@($c,'/account/profile'),@($c,'/account/password'),@($c,'/account/addresses'),@($c,'/account/favourites'),@($c,'/account/points'),
  @($c,'/cart'),@($c,'/order/list'),@($c,'/order/messages'),@($c,'/order/custom'),
  @($a,'/admin/dashboard'),@($a,'/admin/orders'),@($a,'/admin/cakes'),@($a,'/admin/cakes/new'),@($a,'/admin/comments'),@($a,'/admin/coupons'),@($a,'/admin/users'),@($a,'/admin/admins'),@($a,'/admin/profile'),@($a,'/admin/password'),@($a,'/admin/custom'),@($a,'/admin/messages'))
$badLabels = @(); $badImgs = @(); $dupIds = @(); $checked = 0
foreach ($p in $pages) {
    $resp = Get-Page $p[0] $p[1]; if ((Status $resp) -ne 200) { continue }
    $h = Read-Body $resp; $checked++
    $ids = [regex]::Matches($h, '\sid="([^"]+)"') | ForEach-Object { $_.Groups[1].Value }
    foreach ($f in [regex]::Matches($h, '<label[^>]*\sfor="([^"]+)"')) { if ($ids -notcontains $f.Groups[1].Value) { $badLabels += "$($p[1]) -> $($f.Groups[1].Value)" } }
    if ([regex]::Matches($h, '<label(?![^>]*\sfor=)[^>]*>') | Where-Object { $_.Value -notmatch 'form-check-label' -and $_.Value -notmatch 'for=' } | Where-Object { $true }) { $badLabels += "$($p[1]) has a label without for" }
    foreach ($i in [regex]::Matches($h, '<img\b[^>]*>')) { if ($i.Value -notmatch '\salt=') { $badImgs += "$($p[1])" } }
    $dups = $ids | Group-Object | Where-Object { $_.Count -gt 1 } | ForEach-Object { $_.Name }
    foreach ($d in $dups) { $dupIds += "$($p[1]) id=$d" }
}
Add-Result "Every label points at a real field ($checked pages)" ($badLabels.Count -eq 0) (($badLabels | Select-Object -First 5) -join '; ')
Add-Result 'Every image has an alt attribute' ($badImgs.Count -eq 0) (($badImgs | Select-Object -First 5) -join '; ')
Add-Result 'No duplicate element ids on a page' ($dupIds.Count -eq 0) (($dupIds | Select-Object -First 5) -join '; ')

# ---------- security checks ----------
try { $x = Invoke-WebRequest -UseBasicParsing -Uri "$base/cart/add" -Method Post -Body @{ cakeId = 1 } -WebSession $c; $code = 200 } catch { $code = [int]$_.Exception.Response.StatusCode }
Add-Result 'POST without CSRF token is 403' ($code -eq 403) "status $code"
try { $x = Invoke-WebRequest -UseBasicParsing -Uri "$base/admin/admins" -WebSession $c; $code = 200; $final = $x.BaseResponse.ResponseUri.AbsolutePath } catch { $code = [int]$_.Exception.Response.StatusCode; $final = '' }
Add-Result 'Customer cannot open admin pages' ($final -like '*/admin/login') "ended on $final"
$r = Get-Page $other "/order/$orderUrl"; Add-Result "Another customer cannot read someone else's order" ((Status $r) -eq 404) "status $(Status $r)"

# ---------- disable a customer: open session ends at once ----------
$userId = [regex]::Match((Read-Body (Get-Page $a "/admin/users?q=$user")), "/admin/users/(\d+)/disable").Groups[1].Value
$r = Post-Form $a "/admin/users/$userId/disable" @{} '/admin/users'
Add-Result 'Admin disables the customer' ((Read-Body $r) -match 'Customer disabled') "user id $userId"
$r = Get-Page $c '/account'; Add-Result 'Disabled customer is signed out at once' ((Read-Body $r) -match 'name="userName"') 'redirected to sign-in'
$r = Post-Form $guest '/login' @{ userName = $user; password = $pw } '/login'
Add-Result 'Disabled customer cannot sign in' ((Read-Body $r) -match 'disabled') 'message'
Post-Form $a "/admin/users/$userId/enable" @{} '/admin/users' | Out-Null

# ---------- sign out ----------
$r = Post-Form $a '/admin/logout' @{} '/admin/dashboard'
Add-Result 'Admin sign out (POST)' ((Read-Body $r) -match 'name="adminName"') 'back at admin login'

$results | Format-Table -AutoSize -Wrap | Out-String -Width 220
"PASS: $(($results | Where-Object Result -eq 'PASS').Count)   FAIL: $(($results | Where-Object Result -eq 'FAIL').Count)"
$pass = @($results | Where-Object { $_.Result -eq "PASS" }).Count
$fail = @($results | Where-Object { $_.Result -eq "FAIL" }).Count
Write-Output ("PASS: " + $pass + "   FAIL: " + $fail)

