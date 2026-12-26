<div dir="rtl" align="center">
  <img src="assets/zoomjo-logo.svg" width="128" height="128" alt="لوگوی ZoomJo VPN" />
  <h1>ZoomJo VPN</h1>
  <p><strong>رابطی ساده و امروزی برای نسخهٔ اندرویدی Aether</strong></p>
  <p>
    <a href="https://github.com/Z5GIT/Zvp/releases/latest"><img src="https://img.shields.io/github/v/release/Z5GIT/Zvp?style=for-the-badge&color=176BFF" alt="آخرین نسخه"></a>
    <a href="https://github.com/Z5GIT/Zvp/actions/workflows/build-apk.yml"><img src="https://img.shields.io/github/actions/workflow/status/Z5GIT/Zvp/build-apk.yml?branch=main&style=for-the-badge&label=Build" alt="وضعیت ساخت"></a>
  </p>
  <p>
    <a href="README.md">English</a> ·
    <a href="https://github.com/Z5GIT/Zvp/releases">انتشارها</a> ·
    <a href="https://github.com/Z5GIT/Zvp/issues">گزارش مشکل</a>
  </p>
</div>

---

<div align="center" dir="rtl">

### آمار پروژه

<a href="https://hits.sh/github.com/Z5GIT/Zvp/"><img src="https://hits.sh/github.com/Z5GIT/Zvp.svg?label=بازدید%20README&color=176BFF&style=for-the-badge" alt="بازدید README"></a>
<a href="https://github.com/Z5GIT/Zvp/releases"><img src="https://img.shields.io/github/downloads/Z5GIT/Zvp/total?label=دانلود%20APK&style=for-the-badge&color=176BFF" alt="دانلود APK"></a>
<img src="https://YOUR-WORKER-DOMAIN/badge/clicks.svg" alt="مجموع کلیک لینک‌ها">

</div>

> [!NOTE]
> بازدید README با سرویس Hits و دانلود APK از آمار رسمی GitHub Releases خوانده می‌شود. شمارندهٔ کلیک پس از راه‌اندازی Cloudflare Worker موجود در پوشهٔ `tracking` فعال می‌شود. باید دامنهٔ Worker را جایگزین `YOUR-WORKER-DOMAIN` کنید و لینک‌های README را از مسیر آن عبور دهید. GitHub اجازهٔ اجرای اسکریپت شمارش کلیک در README را نمی‌دهد.

## دانلود

[![دریافت آخرین APK](https://img.shields.io/badge/Download-Latest%20APK-176BFF?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Z5GIT/Zvp/releases/latest)

فایل APK مناسب دستگاه را از [صفحهٔ انتشارهای GitHub](https://github.com/Z5GIT/Zvp/releases/latest) دریافت کنید. برای بیشتر گوشی‌های جدید، نسخهٔ **`arm64-v8a`** مناسب است. اگر معماری دستگاه را نمی‌دانید، **`universal`** را انتخاب کنید.

> [!IMPORTANT]
> این مخزن شامل سورس و اسکریپت‌های ساخت است، نه فایل آمادهٔ نصب. نسخه‌های قابل نصب در بخش Releases منتشر می‌شوند.

## دربارهٔ پروژه

ZoomJo رابط برنامهٔ اندرویدی Aether را بازطراحی می‌کند و مسیرهای اتصال و تنظیماتی را که در سورس بالادست وجود دارند حفظ می‌کند. وضعیت اتصال و اطلاعات زنده باید از خود برنامه دریافت شوند، نه از مقادیر نمایشی و ثابت.

روش‌های اتصال قابل استفاده به امکانات موجود در نسخهٔ مشخص‌شدهٔ سورس بالادست و مواردی که در نسخهٔ فعلی با موفقیت ساخته شده‌اند محدود هستند. برای جزئیات، یادداشت انتشار و وضعیت ساخت را بررسی کنید.

> [!WARNING]
> دسترس‌پذیری VPN به سرویس انتخاب‌شده، زیرساخت آن و شرایط شبکه بستگی دارد. هیچ روش اتصالی روی همهٔ شبکه‌ها تضمین‌شده نیست.

## نصب

۱. وارد [صفحهٔ آخرین انتشار](https://github.com/Z5GIT/Zvp/releases/latest) شوید.

۲. فایل APK مناسب دستگاه را دریافت کنید. بیشتر گوشی‌های جدید از `arm64-v8a` استفاده می‌کنند؛ اگر مطمئن نیستید، `universal` را انتخاب کنید.

۳. فایل را باز کنید و مراحل نصب اندروید را انجام دهید.

در مستندات فعلی پروژه، حداقل نسخهٔ پشتیبانی‌شده **Android 8.0 (API 26)** اعلام شده است. برای تغییرات احتمالی، یادداشت انتشار را بررسی کنید.

## ساخت از سورس

از دستورالعمل‌ها و اسکریپت‌های ساخت موجود در مخزن استفاده کنید:

```bash
bash tools/build.sh
```

کلید امضا و فایل `keystore.properties` را خصوصی نگه دارید و هرگز آن‌ها را در مخزن عمومی قرار ندهید.

## اطلاعات پروژه

- **مخزن:** [Z5GIT/Zvp](https://github.com/Z5GIT/Zvp)
- **شناسهٔ برنامه:** `ir.zoomjo.vpn`
- **پروژهٔ بالادست:** [Aether](https://github.com/QW-AI-Code/Aether)

## مجوز

ZoomJo پروژه‌ای مستقل است و انتشار رسمی Aether یا سرویس‌های دیگر نیست. برای اطلاع از مجوزها و شرایط بازنشر، فایل `THIRD_PARTY_AND_LICENSES.md` و مخزن پروژهٔ بالادست را بررسی کنید.
