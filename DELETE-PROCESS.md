# পুরোনো ফাইল ডিলিট প্রক্রিয়া (File Deletion Process)

এই ডকুমেন্টে ব্যাখ্যা করা হলো কীভাবে `masum-youtube` রিপো থেকে পুরোনো Gemini/YouTube অ্যাপের ফাইল মুছে ফেলা হয়। ভবিষ্যতে একই ধরনের কাজ করলে এই প্রক্রিয়া অনুসরণ করুন।

## কখন দরকার

রিপোতে যখন পুরোনো অ্যাপের (Gemini/YouTube) ফাইল থাকে এবং নতুন অ্যাপ (APK Backup) চালু করা হয়, তখন পুরোনো ফাইল বিল্ড ভাঙতে পারে (যেমন Glide dependency error)। তখন পুরোনো ফাইল ডিলিট বা বিল্ডে বাদ দিতে হয়।

## পদ্ধতি ১ — ফাইল ডিলিট (স্থায়ী)

1. `get_file_contents` দিয়ে ফোল্ডারের সব ফাইল তালিকা করুন।
2. প্রতিটি ফাইল `delete_file` দিয়ে একটা একটা করে ডিলিট করুন।
3. সিস্টেমের নিরাপত্তা-নিয়মে প্রতিটি ডিলিটের আগে `confirm_action` দিয়ে অনুমোদন নিতে হয় — একবারে একটির বেশি করা যায় না।
4. প্রতিটি ডিলিট একটি আলাদা commit তৈরি করে।

## পদ্ধতি ২ — বিল্ডে অটো-ডিলিট (ওয়ার্কফ্লো ধাপ)

`.github/workflows/build-apk.yml`-এ বিল্ডের আগে এই ধাপ রাখা আছে:

```yaml
- name: Remove legacy app files
  run: |
    rm -rf app/src/main/java app/src/main/res app/src/main/AndroidManifest.xml
```

এতে প্রতিবার বিল্ডের সময় পুরোনো ফাইল স্বয়ংক্রিয়ভাবে মুছে যায়, রিপোতে ফাইল থাকলেও বিল্ডে ঢোকে না।

## সম্পন্ন ডিলিটের রেকর্ড (২০২৬-১২-২৮)

নিচের পুরোনো Gemini/YouTube ফাইলগুলো ইতিমধ্যে ডিলিট করা হয়েছে:

- `app/src/main/java/com/masum/youtube/MainActivity.kt`
- `app/src/main/java/com/masum/youtube/PlayerActivity.kt`
- `app/src/main/java/com/masum/youtube/SettingsActivity.kt`
- `app/src/main/java/com/masum/youtube/RecentStore.kt`
- `app/src/main/java/com/masum/youtube/VideoId.kt`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/drawable/ic_launcher.xml`
- `app/src/main/res/drawable/ic_masum_voice.xml`
- `app/src/main/res/drawable/ic_youtube_logo.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/themes.xml`
- `app/src/main/res/xml/shortcuts.xml`

এরপর `app/src/main` খালি; রিপোতে শুধু APK Backup অ্যাপ (`app/src/backup`, প্যাকেজ `com.masum.apkbackup`) আছে।

## গুরুত্বপূর্ণ নোট

- **ব্যাকআপ অ্যাপের ফাইল কখনো ডিলিট করবেন না** — সেগুলো `app/src/backup/`-এ।
- দ্রুত পরপর পুশ করলে `cancel-in-progress: true`-এর কারণে আগের বিল্ড বাতিল হয়ে যায়; তাই ডিলিট শেষ করে একবার অপেক্ষা করুন।
