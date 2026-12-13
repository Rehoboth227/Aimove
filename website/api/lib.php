<?php
/* Shared helpers for the Rehoflames form endpoints. */
declare(strict_types=1);

function rf_config(): array {
    static $c = null;
    return $c ??= require __DIR__ . '/config.php';
}

function rf_wants_json(): bool {
    return str_contains($_SERVER['HTTP_ACCEPT'] ?? '', 'application/json');
}

/** Send a result as JSON (fetch) or as a small HTML page (plain form post without JavaScript). */
function rf_respond(bool $ok, string $message, array $extra = [], int $code = 200): never {
    http_response_code($ok ? $code : ($code === 200 ? 400 : $code));
    if (rf_wants_json()) {
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode(['ok' => $ok, ($ok ? 'message' : 'error') => $message] + $extra, JSON_UNESCAPED_UNICODE);
        exit;
    }
    $back = htmlspecialchars($_SERVER['HTTP_REFERER'] ?? '../index.html', ENT_QUOTES);
    $m = htmlspecialchars($message, ENT_QUOTES);
    $tag = isset($extra['tag']) ? '<p>Your tag code: <b>' . htmlspecialchars($extra['tag'], ENT_QUOTES) . '</b></p>' : '';
    header('Content-Type: text/html; charset=utf-8');
    echo "<!DOCTYPE html><meta charset=utf-8><meta name=viewport content='width=device-width,initial-scale=1'><title>Rehoflames</title>"
       . "<body style='font:18px/1.6 Georgia,serif;background:#161B19;color:#EFE7DA;display:grid;place-items:center;min-height:100vh;margin:0;padding:24px'>"
       . "<main style='max-width:520px'><h1 style='color:#E0662B'>" . ($ok ? 'Thank you' : 'Please try again') . "</h1><p>$m</p>$tag<p><a style='color:#E9A54B' href='$back'>Go back</a></p></main>";
    exit;
}

function rf_require_post(): void {
    if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') rf_respond(false, 'Please use the form on the website.', [], 405);
    // reject cross-site posts when the browser tells us where it came from
    $origin = $_SERVER['HTTP_ORIGIN'] ?? '';
    if ($origin !== '' && parse_url($origin, PHP_URL_HOST) !== parse_url('http://' . ($_SERVER['HTTP_HOST'] ?? ''), PHP_URL_HOST)) {
        rf_respond(false, 'This form can only be sent from the Rehoflames website.', [], 403);
    }
    // honeypot: real people never fill the hidden "website" field
    if (trim((string)($_POST['website'] ?? '')) !== '') rf_respond(true, 'Received. Thank you.');
}

/** Clean one text field: trimmed, control characters removed, length capped. */
function rf_text(string $key, int $max = 200, bool $required = false, string $label = ''): string {
    $v = $_POST[$key] ?? '';
    if (is_array($v)) $v = '';
    $v = trim(preg_replace('/[\x00-\x08\x0B\x0C\x0E-\x1F\x7F]/u', '', (string)$v) ?? '');
    if (mb_strlen($v) > $max) $v = mb_substr($v, 0, $max);
    if ($required && $v === '') rf_respond(false, 'Please fill in ' . ($label ?: $key) . '.');
    return $v;
}

/** A list of checkbox values, kept only if they are in the allowed list. */
function rf_list(string $key, array $allowed): array {
    $v = $_POST[$key] ?? [];
    if (!is_array($v)) $v = [$v];
    return array_values(array_intersect($allowed, array_map('strval', $v)));
}

/** One choice from an allowed list, or ''. */
function rf_choice(string $key, array $allowed): string {
    $v = (string)($_POST[$key] ?? '');
    return in_array($v, $allowed, true) ? $v : '';
}

function rf_dir(string $kind): string {
    $base = rtrim(rf_config()['data_dir'], '/');
    $dir = "$base/$kind";
    if (!is_dir($dir) && !mkdir($dir, 0770, true) && !is_dir($dir)) rf_respond(false, 'The server could not save your form. Please try again later.', [], 500);
    return $dir;
}

function rf_rate_limit(string $kind): void {
    $limit = (int)(rf_config()['rate_limit_per_hour'] ?? 10);
    $ip = $_SERVER['REMOTE_ADDR'] ?? 'unknown';
    $file = rf_dir('_rate') . '/' . hash('sha256', $kind . '|' . $ip) . '.json';
    $now = time();
    $hits = is_file($file) ? (json_decode((string)file_get_contents($file), true) ?: []) : [];
    $hits = array_values(array_filter($hits, fn($t) => $t > $now - 3600));
    if (count($hits) >= $limit) rf_respond(false, 'Too many submissions from this connection. Please try again in an hour.', [], 429);
    $hits[] = $now;
    file_put_contents($file, json_encode($hits), LOCK_EX);
}

function rf_id(string $prefix): string {
    $alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
    $s = '';
    for ($i = 0; $i < 6; $i++) $s .= $alphabet[random_int(0, strlen($alphabet) - 1)];
    return "$prefix-$s";
}

/** Save a record as data/<kind>/<id>.json. */
function rf_save(string $kind, string $id, array $record): void {
    $file = rf_dir($kind) . '/' . preg_replace('/[^A-Z0-9-]/', '', $id) . '.json';
    $record = ['id' => $id, 'created_at' => date('c')] + $record;
    if (file_put_contents($file, json_encode($record, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE), LOCK_EX) === false) {
        rf_respond(false, 'The server could not save your form. Please try again later.', [], 500);
    }
    rf_notify($kind, $record);
}

function rf_notify(string $kind, array $record): void {
    $to = rf_config()['notify_email'] ?? '';
    if ($to === '' || !function_exists('mail')) return;
    $lines = [];
    foreach ($record as $k => $v) $lines[] = $k . ': ' . (is_array($v) ? implode(', ', $v) : (string)$v);
    @mail($to, "Rehoflames: new $kind", implode("\n", $lines), 'From: ' . (rf_config()['from_email'] ?? $to));
}

/** Read every record of a kind, newest first. */
function rf_all(string $kind): array {
    $dir = rtrim(rf_config()['data_dir'], '/') . "/$kind";
    $out = [];
    foreach (glob("$dir/*.json") ?: [] as $f) {
        $r = json_decode((string)file_get_contents($f), true);
        if (is_array($r)) $out[] = $r;
    }
    usort($out, fn($a, $b) => strcmp($b['created_at'] ?? '', $a['created_at'] ?? ''));
    return $out;
}
