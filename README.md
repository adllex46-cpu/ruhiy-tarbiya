# Ruhiy tarbiya

Kitobdan («Ruhiy tarbiya», «Riyozus solihiyn») o'qilgan yaxshi xulqlarni hayotga ko'chirish va illatlardan asta chekinish uchun ilova.

- `web/index.html` — butun ilova (veb va Android uchun bitta manba). Yozuvlar faqat foydalanuvchi qurilmasida saqlanadi.
- `android/` — WebView qobig'i: kunlik eslatmalar va yangilanish tekshiruvi.
- `version.json` — ilova har ochilganda shu faylni tekshiradi.

## Yangi versiya chiqarish
1. `web/index.html` yoki `android/` ga o'zgartirish kiritish.
2. `KEYSTORE=... KS_PASS=... ./android/build.sh <versionCode> <versionName>` (versionCode har safar oshadi).
3. GitHub'da `v<versionName>` relizini ochib, `android/build/ruhiy-tarbiya.apk` ni yuklash.
4. `version.json` dagi `versionCode`, `versionName`, `apk` va `notes` ni yangilash.

Imzo kaliti omborda saqlanmaydi. Yangilanish telefonga o'rnatilishi uchun har doim o'sha kalit bilan imzolash shart.

Diniy matnlar o'z so'zimiz bilan yozilgan qisqa mazmun; oyat va hadis ma'nolari ulamo tomonidan tekshirilishi kerak.
