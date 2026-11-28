# Add project specific ProGuard rules here.
# See http://<scrubbed-url-domain>/guide/developing/tools/proguard.html

# Fragments are instantiated by name from the navigation graph.
-keep class com.mindorks.sample.whatsapp.screen.**.*Fragment { <init>(); }

#-keepattributes SourceFile,LineNumberTable
#-renamesourcefileattribute SourceFile
