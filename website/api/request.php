<?php
/* Faith Line: prayer requests, community needs and testimonies. */
declare(strict_types=1);
require __DIR__ . '/lib.php';
rf_require_post();
rf_rate_limit('requests');

$type = rf_choice('type', ['prayer', 'need', 'testimony']) ?: 'prayer';
$rec = [
    'type'     => $type,
    'name'     => rf_text('name', 120, true, 'your name'),
    'contact'  => rf_text('contact', 160, true, 'a phone number or email'),
    'location' => rf_text('location', 160),
    'message'  => rf_text('message', 4000, true, 'your message'),
    'status'   => 'New',
];
rf_save('requests', rf_id('RQ'), $rec);

$reply = [
    'prayer'    => 'Your request has reached the Faith Line. Someone will pray with you and get in touch.',
    'need'      => 'Thank you for telling us. We will look into this need and pray over it.',
    'testimony' => 'Thank you for sharing what God has done. Glory to Him.',
][$type];
rf_respond(true, $reply);
