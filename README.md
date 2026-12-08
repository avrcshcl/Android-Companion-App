# Android Companion App

Application Demo
[![Video Preview](https://github.com/avrcshcl/Android-Companion-App/edit/master/demo.mp4)](https://github.com/avrcshcl/Android-Companion-App/edit/master/demo.mp4)

## How to run the application ?

   1. Follow the process for creating a connected device detailed at this Amazon link  https://developer.amazon.com/appsandservices/solutions/alexa/alexa-voice-service/getting-started-with-the-alexa-voice-service.
   2. Also see this github link for better understanding https://github.com/alexa/alexa-avs-sample-app. **Don't forget to enable your
   security profile for Login with Amazon!**
   3. Add your **api_key.txt** file (part of the Amazon process) to the **app/src/main/assets** folder.
   4. Enter the **PRODUCT_ID** in the Source that you configured for "Application Type Id" above(part of the Amazon process).
   
   ```
   Fill in the Device type ID here or Application type ID 
   private static final String PRODUCT_ID = "xxxxxxxxx"; //used to identify the product during Authorization
   ```
    
   5. Build and run the app using Gradle from the command line or Android Studio!
   
   
## License
This project is licensed under the Apache License, Version 2.0.

You may obtain a copy of the License at:

https://www.apache.org/licenses/LICENSE-2.0
 
