# NÃO TESTADO: ainda não existe build de release. Regras para o JNA e para os bindings do UniFFI,
# que acessam classes e campos por reflexão. Confirme com um release real antes de publicar.
-dontwarn java.awt.*
-keep class com.sun.jna.** { *; }
-keepclassmembers class * extends com.sun.jna.* { public *; }
-keep class com.voxezra.ffi.** { *; }
