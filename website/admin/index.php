<?php
/* Rehoflames admin: view registrations, Faith Line requests and subscribers; approve; export CSV. */
declare(strict_types=1);
require dirname(__DIR__) . '/api/lib.php';

session_set_cookie_params(['httponly' => true, 'samesite' => 'Strict', 'secure' => !empty($_SERVER['HTTPS'])]);
session_start();
$cfg = rf_config();
$hash = $cfg['admin_password_hash'] ?? '';
$h = fn($v) => htmlspecialchars(is_array($v) ? implode(', ', $v) : (string)$v, ENT_QUOTES);
if (empty($_SESSION['csrf'])) $_SESSION['csrf'] = bin2hex(random_bytes(16));
$csrf = $_SESSION['csrf'];
$err = '';

if (($_POST['action'] ?? '') === 'login') {
    usleep(400000); // slow down guessing
    if ($hash !== '' && password_verify((string)($_POST['password'] ?? ''), $hash)) {
        session_regenerate_id(true); $_SESSION['admin'] = true;
        header('Location: index.php'); exit;
    }
    $err = $hash === '' ? 'Set admin_password_hash in api/config.php first.' : 'That password is not right.';
}
if (($_GET['logout'] ?? '') === '1') { $_SESSION = []; session_destroy(); header('Location: index.php'); exit; }
$in = !empty($_SESSION['admin']);

$kinds = ['registrations' => 'Registrations', 'teens' => 'Teens', 'requests' => 'Faith Line', 'subscribers' => 'Subscribers'];
$kind = array_key_exists($_GET['k'] ?? '', $kinds) ? $_GET['k'] : 'registrations';

if ($in && ($_POST['action'] ?? '') === 'status' && hash_equals($csrf, (string)($_POST['csrf'] ?? ''))) {
    $id = preg_replace('/[^A-Z0-9-]/', '', (string)($_POST['id'] ?? ''));
    $file = rtrim($cfg['data_dir'], '/') . "/$kind/$id.json";
    $new = in_array($_POST['status'] ?? '', ['Approved', 'Pending', 'Done', 'New'], true) ? $_POST['status'] : null;
    if ($id && $new && is_file($file)) {
        $r = json_decode((string)file_get_contents($file), true);
        $r['status'] = $new; $r['status_changed'] = date('c');
        file_put_contents($file, json_encode($r, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE), LOCK_EX);
    }
    header("Location: index.php?k=$kind"); exit;
}

$rows = $in ? rf_all($kind) : [];

if ($in && ($_GET['csv'] ?? '') === '1') {
    $cols = [];
    foreach ($rows as $r) foreach (array_keys($r) as $c) $cols[$c] = true;
    header('Content-Type: text/csv; charset=utf-8');
    header("Content-Disposition: attachment; filename=rehoflames-$kind-" . date('Y-m-d') . '.csv');
    $out = fopen('php://output', 'w');
    fwrite($out, "\xEF\xBB\xBF");
    fputcsv($out, array_keys($cols));
    foreach ($rows as $r) {
        // stop spreadsheet formula injection
        fputcsv($out, array_map(function ($c) use ($r) {
            $v = $r[$c] ?? ''; $v = is_array($v) ? implode('; ', $v) : (is_bool($v) ? ($v ? 'yes' : 'no') : (string)$v);
            return preg_match('/^[=+\-@]/', $v) ? "'" . $v : $v;
        }, array_keys($cols)));
    }
    exit;
}
?><!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="robots" content="noindex">
<title>Rehoflames admin</title><link rel="icon" href="../assets/img/favicon.svg">
<style>
body{margin:0;font:15px/1.5 "Hanken Grotesk",Arial,sans-serif;background:#F8F4EC;color:#2A2623}
header{background:#161B19;color:#EFE7DA;padding:14px 20px;display:flex;align-items:center;gap:20px;flex-wrap:wrap}
header img{height:30px}header nav{display:flex;gap:6px;flex-wrap:wrap}
header a{color:#EFE7DA;text-decoration:none;padding:8px 14px;border-radius:999px}
header a.on{background:#B8441E}header .out{margin-left:auto;opacity:.7}
main{padding:20px;max-width:1300px;margin:0 auto}
.bar{display:flex;justify-content:space-between;align-items:center;margin-bottom:14px;flex-wrap:wrap;gap:10px}
.btn{display:inline-block;border:1px solid #B8441E;color:#B8441E;background:#fff;border-radius:999px;padding:8px 16px;font:600 14px inherit;cursor:pointer;text-decoration:none}
.btn.fill{background:#B8441E;color:#fff}
.scroll{overflow-x:auto;background:#fff;border:1px solid #E5DCCD;border-radius:12px}
table{border-collapse:collapse;width:100%}th,td{text-align:left;padding:10px;border-bottom:1px solid #EFE7DA;vertical-align:top}
th{font-size:13px;color:#6b625b;white-space:nowrap}
details summary{cursor:pointer;color:#B8441E}details dl{display:grid;grid-template-columns:auto 1fr;gap:4px 14px;margin:8px 0;font-size:13px}dt{color:#6b625b}
.pill{padding:2px 10px;border-radius:999px;background:#f3e6d8;color:#7A2E14;font-size:12px;font-weight:600}.pill.ok{background:#e3f0e5;color:#2f5d3a}
.login{max-width:360px;margin:12vh auto;background:#fff;border:1px solid #E5DCCD;border-radius:16px;padding:28px}
.login input{width:100%;font:inherit;font-size:16px;padding:12px;border:1px solid #d9ccb8;border-radius:10px;margin:10px 0}
.err{color:#b0341a}
</style></head><body>
<?php if (!$in): ?>
  <form class="login" method="post">
    <img src="../assets/img/rehoflames-lockup-horizontal.svg" alt="Rehoflames" style="height:36px;margin-bottom:12px">
    <h1 style="font:700 22px Georgia,serif;margin:0 0 4px">Admin sign-in</h1>
    <input type="hidden" name="action" value="login">
    <label>Password<input type="password" name="password" required autofocus autocomplete="current-password"></label>
    <?php if ($err): ?><p class="err"><?= $h($err) ?></p><?php endif ?>
    <button class="btn fill" type="submit">Sign in</button>
  </form>
<?php else: ?>
  <header><img src="../assets/img/rehoflames-lockup-horizontal-dark.svg" alt="Rehoflames">
    <nav><?php foreach ($kinds as $k => $label): ?><a class="<?= $k === $kind ? 'on' : '' ?>" href="?k=<?= $k ?>"><?= $label ?></a><?php endforeach ?></nav>
    <a class="out" href="?logout=1">Sign out</a></header>
  <main>
    <div class="bar"><b><?= count($rows) ?> <?= strtolower($kinds[$kind]) ?></b><a class="btn" href="?k=<?= $kind ?>&csv=1">Download CSV</a></div>
    <div class="scroll"><table>
      <thead><tr><th>Date</th><th>ID</th><th>Name / email</th><th>Contact</th><th>Details</th><th>Status</th></tr></thead>
      <tbody>
      <?php if (!$rows): ?><tr><td colspan="6">Nothing here yet.</td></tr><?php endif ?>
      <?php foreach ($rows as $r):
        $name = $kind === 'registrations' ? trim(($r['surname'] ?? '') . ' ' . ($r['other_names'] ?? '')) : ($r['name'] ?? $r['email'] ?? '');
        if ($kind === 'teens') $name .= ' (' . ($r['age'] ?? '') . ')';
        $contact = in_array($kind, ['registrations', 'teens'], true) ? ($kind === 'teens' ? ($r['guardian'] ?? '') . ' · ' : '') . ($r['phone'] ?? '') . ' ' . ($r['email'] ?? '') : ($r['contact'] ?? '');
        $summary = $kind === 'teens' ? $h($r['age_group'] ?? '') : ($kind === 'registrations' ? $h($r['services'] ?? []) : ($kind === 'requests' ? $h(ucfirst($r['type'] ?? '')) . ': ' . $h(mb_strimwidth($r['message'] ?? '', 0, 90, '…')) : ''));
        $status = $r['status'] ?? '';
      ?>
        <tr>
          <td><?= $h(substr($r['created_at'] ?? '', 0, 10)) ?></td>
          <td><code><?= $h($r['id'] ?? '') ?></code></td>
          <td><b><?= $h($name) ?></b></td>
          <td><?= $h($contact) ?></td>
          <td><?= $summary ?>
            <details><summary>All details</summary><dl><?php foreach ($r as $k => $v): ?><dt><?= $h($k) ?></dt><dd><?= $h(is_bool($v) ? ($v ? 'yes' : 'no') : $v) ?></dd><?php endforeach ?></dl></details></td>
          <td><?php if ($status !== ''): ?>
            <span class="pill <?= in_array($status, ['Approved', 'Done'], true) ? 'ok' : '' ?>"><?= $h($status) ?></span>
            <?php $next = $kind === 'registrations' ? ($status === 'Approved' ? 'Pending' : 'Approved') : ($status === 'Done' ? 'New' : 'Done'); ?>
            <form method="post" style="margin-top:6px"><input type="hidden" name="csrf" value="<?= $csrf ?>"><input type="hidden" name="action" value="status"><input type="hidden" name="id" value="<?= $h($r['id'] ?? '') ?>"><input type="hidden" name="status" value="<?= $next ?>"><button class="btn" type="submit">Mark <?= strtolower($next) ?></button></form>
          <?php endif ?></td>
        </tr>
      <?php endforeach ?>
      </tbody></table></div>
  </main>
<?php endif ?>
</body></html>
