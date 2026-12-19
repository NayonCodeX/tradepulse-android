# TradePulse Android — Floating Bot

<p align="center"><img src="icon-512.png" width="128" alt="TradePulse logo"></p>

ভাসমান বট বাটনসহ TradePulse Android অ্যাপ। Quotex-এর ওপরে বট ভেসে থাকবে, ট্যাপে সেরা মার্কেট + UP/DOWN দেখাবে।

- Live: https://tradepulse-nayoncodex.vercel.app/
- Credit: Nayon Ahamed (NayonCodeX) — https://github.com/NayonCodeX
- সিগন্যাল গ্যারান্টি নয়; Quotex লগইন/অটো-ট্রেড নেই।

## আপডেট নোটিফিকেশন
অ্যাপ খুললে ব্যাকগ্রাউন্ডে (৬ ঘণ্টায় একবার) GitHub-এর `version.json` চেক করে; নতুন ভার্সন থাকলে নোটিফিকেশন + ডায়ালগ আসে। ম্যানুয়াল চেক: "🔄 আপডেট" বাটন।
নতুন রিলিজের সময়: `app/build.gradle`-এ versionCode/versionName বাড়াও, `version.json`-এ একই সংখ্যা বসাও, GitHub Release-এ APK আপলোড করো — পুরোনো অ্যাপে অটোমেটিক নোটিফিকেশন যাবে।
