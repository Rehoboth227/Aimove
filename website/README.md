# Rehoflames website

A one-page site for Rehoflames plus a registration page. Plain HTML, CSS and JavaScript, with PHP only for the forms and admin area. No build step, frameworks or external scripts.

```
index.html            the site
join.html             partner registration form
assets/css/style.css  all styles (brand colours and fonts)
assets/js/main.js     nav, before/after hero, accordion, venom buttons, liquid river, forms
assets/js/effects.js  exploded view, spiral gallery, 3D parallax, dither clock, particle portrait, ASCII fire
api/                  form endpoints (PHP 8.1+)
admin/                password-protected list of submissions, approvals and CSV export
data/                 where submissions are saved (blocked from the web)
```

## The 10 effects and where they are

| Effect | Section | What it does |
|---|---|---|
| Before/after hero | Top of the page | Drag to compare a dry, dark village with the same village restored |
| Liquid distortion | The Call | The river from the 2015 vision ripples as you move across it |
| Exploded view | How the work is built | Scrolling takes the flame apart into the four mandates |
| Image accordion | The four mandates | Panels open to show each mandate's plan |
| Dither explosion | House of Prayer | A dithered ring bursts out around a live Nigeria-time clock showing the current 3-hour watch (30 minutes of prayer opens each one) |
| Spiral gallery | Teaching | The 15 foundations turn on a 3D helix as you scroll |
| 3D parallax | Actionable Love | A layered village scene tilts with the mouse and the scroll |
| Particle portrait | For Ministers | A figure made of embers scatters when touched and gathers again |
| Venom button | Every main button | Dark goo floods from the cursor and throws tendrils |
| ASCII animation | Footer | A fire drawn in text characters under Leviticus 6:13 |

All effects respect "reduce motion" settings and pause when off screen.

## Going live

1. Upload the `website` folder to any PHP 8.1+ host (shared hosting with Apache is fine).
2. Set the admin password in `api/config.php`:
   ```
   php -r "echo password_hash('choose-a-strong-password', PASSWORD_DEFAULT), PHP_EOL;"
   ```
   Paste the result into `admin_password_hash`. The admin page stays locked until you do.
3. Recommended: move `data_dir` outside the public web folder. The bundled `data/` folder is blocked by `.htaccess` on Apache; on Nginx add `location /data/ { deny all; }` and `location ~ ^/api/(config|lib)\.php { deny all; }`.
4. Optional: set `notify_email` to get an email for each submission (needs `mail()` on the server).
5. Open `/admin/` to see registrations, teens, Faith Line requests and subscribers, approve registrations and download CSV files.

## Forms

| Form | Endpoint | Saved to |
|---|---|---|
| Registration (`join.html`) | `api/register.php` | `data/registrations/RF-XXXXXX.json` (the tag code) |
| Prayer request / community need / testimony | `api/request.php` | `data/requests/` |
| Teens programme (free, with parent/guardian consent) | `api/teen.php` | `data/teens/` |
| Newsletter | `api/subscribe.php` | `data/subscribers/` |

Forms work with or without JavaScript. They are protected with input checks, a honeypot field, same-origin checks and a per-connection hourly limit.

## Local preview

```
php -S localhost:8000 -t website
```
Then open http://localhost:8000.
