خطوات بناء الـAPK (من غير كمبيوتر قوي، كله من المتصفح):

1) Firebase: افتح console.firebase.google.com ← Add project ← اعمل مشروع.
   Build ← Firestore Database ← Create database ← Start in test mode.
   من تبويب Rules خليها:
     rules_version = '2';
     service cloud.firestore { match /databases/{db}/documents {
       match /links/{doc=**} { allow read, write: if true; } } }
   Publish.
2) Project settings (علامة الترس) ← انسخ Project ID.
3) افتح الملف app/src/main/java/com/couple/widget/Config.kt وحط الـProject ID مكان PUT_YOUR_PROJECT_ID.
4) github.com ← New repository ← ارفع كل محتوى الفولدر ده (بما فيه فولدر .github).
5) تبويب Actions ← Build APK ← استنى حوالي 5 دقايق ← نزّل CoupleWidget-apk من آخر تشغيل.
6) ابعت الـAPK للتليفونين، ثبّته (اسمح بالتثبيت من مصدر غير معروف).
7) في التطبيق: اكتبوا اسمكم ونفس كود الربط (إنجليزي/أرقام).
8) اضغط مطولاً على الشاشة الرئيسية ← Widgets ← ويدجت إحنا.

ملاحظة: الويدجت بيتحدث لما تفتح التطبيق، وبعدين كل حوالي 30 دقيقة من نفسه.
الـrules اللي فوق مفتوحة لأي حد يعرف الكود، فاختاروا كود طويل وصعب.
