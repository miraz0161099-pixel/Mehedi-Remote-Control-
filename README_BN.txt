Mehedi Remote Control — প্রাথমিক সোর্স প্রজেক্ট

এই ZIP-এ দুটি আলাদা Android অ্যাপের সোর্স আছে:
1) Controller — নিয়ন্ত্রণকারী ফোনের UI
2) Receiver — স্ক্রিন শেয়ার করতে সম্মতি দেওয়ার UI

গুরুত্বপূর্ণ সীমাবদ্ধতা:
এটি প্রথম UI prototype। এখনো ফোন-টু-ফোন নেটওয়ার্ক সংযোগ, লাইভ ভিডিও স্ট্রিম,
অথবা দূর থেকে টাচ পাঠানোর ব্যবস্থা এতে যুক্ত নেই। তাই এটিকে কার্যকর remote-control
APK বলা যাবে না। গোপন নিয়ন্ত্রণের কোডও নেই।

বিল্ড:
- Android Studio-তে এই ফোল্ডারটি খুলুন।
- Gradle sync সম্পন্ন করুন।
- Controller ও Receiver আলাদাভাবে Run/Build করুন।
- Android SDK ও উপযুক্ত Android Gradle Plugin প্রয়োজন।
- Termux-এর Gradle 9.6 দিয়ে এই AGP 8.9.2 প্রজেক্ট সরাসরি build নাও হতে পারে;
  এই প্রজেক্টের জন্য Gradle 8.11.1 এবং JDK 17/21 উপযোগী।

পরবর্তী নিরাপদ ধাপ:
Receiver-এ Android-এর নিজস্ব MediaProjection সম্মতি নিয়ে view-only screen sharing
এবং Controller-এ authenticated viewer যুক্ত করা। Remote touch control যোগ করতে হলে
Android-এর দৃশ্যমান, ব্যবহারকারী-নিয়ন্ত্রিত অনুমতি ও সীমাবদ্ধতা মেনে আলাদা নকশা দরকার।
