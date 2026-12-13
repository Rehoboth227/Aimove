<?php
/* Rehoflames site settings. Edit before going live. */
return [
    // Where submissions are stored. Best practice: a folder OUTSIDE the web root,
    // e.g. dirname(__DIR__, 2) . '/rehoflames-data'. The bundled ../data folder is blocked by .htaccess.
    'data_dir' => dirname(__DIR__) . '/data',

    // Admin password hash. Create one with:  php -r "echo password_hash('your-password', PASSWORD_DEFAULT), PHP_EOL;"
    // The admin page stays locked until this is set.
    'admin_password_hash' => '',

    // Optional: email a copy of each submission here (needs a working mail() on the server). Leave '' to turn off.
    'notify_email' => '',
    'from_email'   => 'no-reply@rehoflames.org',

    // Basic abuse protection: max submissions per IP address per hour, per form.
    'rate_limit_per_hour' => 10,
];
