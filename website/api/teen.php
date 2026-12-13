<?php
/* Teens programme registration: free but required, with parent or guardian consent. */
declare(strict_types=1);
require __DIR__ . '/lib.php';
rf_require_post();
rf_rate_limit('teens');

if (($_POST['consent'] ?? '') !== 'yes') rf_respond(false, 'Please tick the consent box. A parent or legal guardian must agree for anyone under 18.');
$age = (int)rf_text('age', 3, true, 'the age');
if ($age < 10 || $age > 21) rf_respond(false, 'The teens programme is for ages 10 to 21.');
$email = rf_text('email', 200);
if ($email !== '' && !filter_var($email, FILTER_VALIDATE_EMAIL)) rf_respond(false, 'Please check the email address.');

$rec = [
    'status'       => 'New',
    'name'         => rf_text('name', 120, true, "the young person's name"),
    'age'          => $age,
    'age_group'    => $age <= 12 ? 'Pre-teen (10-12)' : ($age <= 17 ? 'Teen (13-17)' : 'Young adult (18-21)'),
    'school'       => rf_text('school', 160),
    'city'         => rf_text('city', 120),
    'guardian'     => rf_text('guardian', 120, true, "the parent or guardian's name"),
    'relationship' => rf_choice('relationship', ['Mother', 'Father', 'Guardian', 'Self (18 or over)', 'Other']),
    'phone'        => rf_text('phone', 40, true, "the parent or guardian's phone"),
    'email'        => $email,
    'interests'    => rf_list('interests', ['Chess', 'Scrabble', 'Table tennis', 'Art and craft', 'Reading club', 'Music']),
    'notes'        => rf_text('notes', 2000),
    'consent'      => true,
];
if ($age < 18 && $rec['relationship'] === 'Self (18 or over)') rf_respond(false, 'For anyone under 18, a parent or legal guardian must fill in this form.');

$id = rf_id('TN');
rf_save('teens', $id, $rec);
rf_respond(true, 'Registered. We will call the parent or guardian with the date and place of the next Teens Hangout.', ['tag' => $id]);
