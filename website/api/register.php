<?php
/* Partner registration: personal details, services (prayer, evangelism, resources) and the oath of service. */
declare(strict_types=1);
require __DIR__ . '/lib.php';
rf_require_post();
rf_rate_limit('registrations');

$services = rf_list('services', ['Prayer', 'Evangelism', 'Resources']);
if (!$services) rf_respond(false, 'Please choose at least one way to serve: prayer, evangelism or resources.');
if (($_POST['oath'] ?? '') !== 'yes') rf_respond(false, 'Please tick the box to take the oath of service.');

$email = rf_text('email', 200);
if ($email !== '' && !filter_var($email, FILTER_VALIDATE_EMAIL)) rf_respond(false, 'Please check your email address.');

$rec = [
    'status'        => 'Pending',
    'title'         => rf_choice('title', ['Mr', 'Mrs', 'Miss', 'Other']),
    'title_other'   => rf_text('titleOther', 60),
    'surname'       => rf_text('surname', 80, true, 'your surname'),
    'other_names'   => rf_text('otherNames', 120, true, 'your other names'),
    'address'       => rf_text('address', 240),
    'city'          => rf_text('city', 80),
    'state'         => rf_text('state', 80),
    'postal_address'=> rf_text('postalAddress', 240),
    'phone'         => rf_text('phone', 40, true, 'your phone number'),
    'email'         => $email,
    'sex'           => rf_choice('sex', ['Male', 'Female']),
    'marital'       => rf_choice('marital', ['Single', 'Engaged', 'Married', 'Divorced']),
    'children'      => rf_text('children', 3),
    'faith'         => 'Christianity',
    'education'     => rf_text('education', 120),
    'profession'    => rf_text('profession', 120),
    'conviction'    => rf_text('conviction', 2000),
    'calling'       => rf_text('calling', 2000),
    'services'      => $services,
];
if (in_array('Prayer', $services, true)) $rec += [
    'prayer_frequency' => rf_choice('prayerFrequency', ['Daily', 'Monthly']),
    'prayer_time'      => rf_text('prayerTime', 5),
    'prayer_duration'  => rf_text('prayerDuration', 20),
    'prayer_days'      => rf_text('prayerDays', 120),
    'prayer_months'    => rf_text('prayerMonths', 120),
];
if (in_array('Evangelism', $services, true)) $rec += [
    'ev_days'      => rf_list('evDays', ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']),
    'ev_dates'     => rf_text('evDates', 120),
    'ev_hours'     => rf_text('evHours', 40),
    'ev_frequency' => rf_choice('evFrequency', ['Daily', 'Monthly', 'Yearly']),
    'ev_nigeria'   => rf_text('evNigeria', 120),
    'ev_africa'    => rf_text('evAfrica', 120),
    'ev_other'     => rf_text('evOther', 120),
    'ev_type'      => rf_list('evType', ['Mass outreach', 'Crusades', 'One on one', 'Two by two']),
    'ev_team'      => rf_text('evTeam', 6),
    'ev_unit'      => rf_choice('evUnit', ['Ushering', 'Follow-up', 'Technical', 'Protocol', 'Choir', 'Lighting', 'Prayer', 'Transportation', 'Security', 'Welfare']),
];
if (in_array('Resources', $services, true)) $rec += [
    'res_type'      => rf_choice('resType', ['Seed', 'Donation', 'Project', 'Commitment']),
    'res_amount'    => rf_text('resAmount', 20),
    'res_frequency' => rf_choice('resFrequency', ['Weekly', 'Monthly', 'Yearly']),
    'res_period'    => rf_text('resPeriod', 80),
    'res_mode'      => rf_choice('resMode', ['Bank transfer', 'Cheque', 'Cash']),
];
$rec += [
    'confirm_by' => rf_choice('confirmBy', ['Text', 'Email', 'Call']),
    'oath'       => true,
    'signature'  => rf_text('signature', 160, true, 'your signature (type your full name)'),
    'signed_on'  => rf_text('signedOn', 10) ?: date('Y-m-d'),
];

$tag = rf_id('RF');
rf_save('registrations', $tag, $rec);
rf_respond(true, 'Thank you, you are registered. Keep your tag code and use it when you give.', ['tag' => $tag]);
