########################################
# Retrofit / OkHttp / Annotations
########################################
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault

# Retrofit interfaces (keep method/param annotations)
-keep class retrofit2.** { *; }
-dontwarn retrofit2.**

-keep class okhttp3.** { *; }
-dontwarn okhttp3.**

-keep interface com.squareup.** { *; }
-dontwarn com.squareup.**

########################################
# Gson (keep model fields)
########################################
# If your models are in com.sparkleserv.sargujapolice.model
-keep class com.sparkleserv.sargujapolice.** { *; }
# Or more specific:
# -keep class com.sparkleserv.sargujapolice.model.** { *; }

# Keep field names if using reflection
-keepclassmembers class * {
  @com.google.gson.annotations.SerializedName <fields>;
}

########################################
# Room (entities, Dao, database)
########################################
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

-keep @androidx.room.Dao class * { *; }
-keepclassmembers class * {
  @androidx.room.* <methods>;
  @androidx.room.* <fields>;
}

# Keep entities and database
-keep class ** extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }

########################################
# Lottie
########################################
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

########################################
# Media3
########################################
-dontwarn androidx.media3.**
-keep class androidx.media3.** { *; }

########################################
# Android PDF Viewer (barteksc)
########################################
-dontwarn com.github.barteksc.**
-keep class com.github.barteksc.** { *; }

########################################
# Picasso (if used)
########################################
-dontwarn com.squareup.picasso.**
-keep class com.squareup.picasso.** { *; }

########################################
# Volley
########################################
-dontwarn com.android.volley.**
-keep class com.android.volley.** { *; }
# Keep generic type information so Gson's TypeToken works
-keepattributes Signature

# Keep Gson core classes
-keep class com.google.gson.** { *; }

# Keep your model classes used with Gson (adjust package to your app)
-keep class com.sparkleserv.sargujapolice.Models.** { *; }
