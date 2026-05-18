<<<<<<<< HEAD:Auth/src/desktopMain/kotlin/io/supabase/auth/server/HttpCallbackHtml.kt
package io.supabase.auth.server
========
package io.github.jan.supabase.auth.native.native.oauth.server
>>>>>>>> cd0f04c (add new auth methods):AuthNative/src/desktopMain/kotlin/io/github/jan/supabase/auth/native/oauth/server/HttpCallbackHtml.kt

internal object HttpCallbackHtml {

    fun landingPage(title: String) = """
            <!DOCTYPE html>
            <html lang="en">
                  <head>
                        <title>$title</title>
                  </head>

                  <body>
                        <script>
                            const hash = location.hash.substring(1);
                            location.href = "/callback?" + hash;
                       </script>
                 </body>
            </html>
        """.trimIndent()

    fun redirectPage(icon: String, title: String, text: String) = """
        <!DOCTYPE html>
        <html>
            <head>
                <meta charset="utf-8">
                <link rel="icon" href="$icon">
                <title>$title</title>
            </head>
            <body style="background-color:#2f3237;">
                <p style="    
                    position: absolute;
                    top: 50%;
                    font-size: 2.5em;
                    left: 50%;
                    -moz-transform: translateX(-50%) translateY(-50%);
                    -webkit-transform: translateX(-50%) translateY(-50%);
                    transform: translateX(-50%) translateY(-50%);
                    font-family: Uni Sans, sans-serif;
                ">$text</p>
                <script>
                    const newURL = location.href.split("?")[0];
                    window.history.replaceState({}, document.title, newURL);
                </script>
            </body>
        </html>
    """.trimIndent()

}