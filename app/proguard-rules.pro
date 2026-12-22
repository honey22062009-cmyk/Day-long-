# Keep JSON model response metadata used through org.json reflection-free access.
-keepclassmembers class org.json.** { *; }

# Preserve the LiteRT-LM native runtime entry points.
-keep class com.google.ai.edge.litertlm.** { *; }

# LiteRT-LM resolves the calculator ToolSet through Kotlin reflection and annotations.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,MethodParameters
-keep class dev.ubs.assistant.CalculatorTools { *; }
