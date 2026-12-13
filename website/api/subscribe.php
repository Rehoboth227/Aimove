<?php
/* Newsletter: monthly field updates. */
declare(strict_types=1);
require __DIR__ . '/lib.php';
rf_require_post();
rf_rate_limit('subscribers');

$email = strtolower(rf_text('email', 200, true, 'your email address'));
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) rf_respond(false, 'Please enter a valid email address.');

// one file per address, so subscribing twice does not create duplicates
$id = 'SB-' . strtoupper(substr(hash('sha256', $email), 0, 10));
rf_save('subscribers', $id, ['email' => $email]);
rf_respond(true, 'You are subscribed. Field updates will come once a month.');
