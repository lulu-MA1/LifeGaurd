// ESP32 firmware for the LifeGuard smart pool safety system.
// Reads an ultrasonic distance sensor (child height at the pool gate) and a
// vibration/limit-switch sensor on the pool gate, controls an electronic door
// lock, and syncs state with the same Firebase Realtime Database used by the
// Android app under the "ControlHeight" node.

// Import Wi-Fi connection and Firebase communication libraries
#include <WiFi.h>
#include <Firebase_ESP_Client.h>

// Insert your own network credentials before flashing
#define WIFI_SSID "YOUR_WIFI_SSID"
#define WIFI_PASSWORD "YOUR_WIFI_PASSWORD"

bool a = false;


//Start Firebase
#include "addons/TokenHelper.h" //Provide the token generation process info.
#include "addons/RTDBHelper.h"  //Provide the RTDB payload printing info and other helper functions.
#define API_KEY "YOUR_FIREBASE_API_KEY"

// Insert your own Firebase Realtime Database URL
#define DATABASE_URL "YOUR_FIREBASE_DATABASE_URL"

FirebaseData fbdo;  //Firebase data object
FirebaseAuth auth;  //Firebase authentication object
FirebaseConfig config;  //Firebase configuration object


TaskHandle_t PostToFirebase;
bool signupOK = false;
// End Firebase

// Start Function Declaration
void SendReadingsToFirebase();
void InitializeWifi();
void SignUpToFirebase();


TaskHandle_t GetReadings;

uint8_t cowr = 0 ;
int distan =0  ;
bool doorr = false ;


float d;
float d2;

const int potPin = 23;
int vibrat = 0;

long readUltrasonicDistance(int triggerPin, int echoPin)
{
  pinMode(triggerPin, OUTPUT);  // Clear the trigger
  digitalWrite(triggerPin, LOW);
  delayMicroseconds(2);
  // Sets the trigger pin to HIGH state for 10 microseconds
  digitalWrite(triggerPin, HIGH);
  delayMicroseconds(10);
  digitalWrite(triggerPin, LOW);
  pinMode(echoPin, INPUT);
  // Reads the echo pin, and returns the sound wave travel time in microseconds
  return pulseIn(echoPin, HIGH);
}

void setup()
{
  Serial.begin(9600); // Start serial communication for debugging
  pinMode(5,OUTPUT); // Set pin 5 as output to control the door lock
  pinMode(potPin, INPUT); // Set potPin (23) as input for the Limit switch

digitalWrite(5,HIGH); // Initially lock the door (pin 5 high = locked)

int cowr = 0 ;
  InitializeWifi(); // Connect to Wi-Fi

  SignUpToFirebase(); // Initialize Firebase and authenticate
}



void SensorReadings(void * parameter)
{
  for(;;)
  {

 d = 0.01723 * readUltrasonicDistance(18,19); // Calculate distance from ultrasonic sensor
    Serial.print("D=  ");

   Serial.println(d);


 d2= 62-d; // Calculate the difference from a predefined threshold (62)
   Serial.print("D2=  ");
   Serial.println(d2);
delay(300);

   if (d2 >= distan){
digitalWrite(5,LOW); // Unlock the door if height condition is met

delay(2000); // Keep the door unlocked for 2 seconds

   }

   else{

if (doorr == true) {
            Serial.println("door open ");
              digitalWrite(5,LOW); // Unlock the door if triggered from the mobile app
              delay(1000);

          }
else {

  digitalWrite(5,HIGH); // Keep the door locked if unauthorized
  viber (); // Call the vibration check function
          }
}
}}



void viber (){
  vibrat = digitalRead(potPin); // Read limit switch state
     Serial.print("vibrat");
  Serial.println(vibrat);
delay(300);


  if (vibrat == 1){
    a = true; // Set an alert if switch is triggered
  Serial.println("true");
  cowr +=1; // Increment the count of unauthorized attempts
  delay (3000); // Wait for 3 seconds to avoid multiple triggers

  }
  else {
a = false; // Reset the alert if no trigger  is detected
  Serial.println("false");

  }

}

void SendReadingsToFirebase(void * parameter)
{
  for(;;)
  {
   if (Firebase.ready() && signupOK){

      if (Firebase.RTDB.setInt(&fbdo, "ControlHeight/vibration_door", a)){ // Send limit switch trigger alert
          Serial.println("PATH: " + fbdo.dataPath());
          Serial.println("TYPE: " + fbdo.dataType());
      }
      else
      {
          Serial.println("Failed to send Heartrate");
          Serial.println("REASON: " + fbdo.errorReason());
      }


       if (Firebase.RTDB.setInt(&fbdo, "ControlHeight/numper_of_wrong", cowr)){ // Send count of unauthrized attempt
          Serial.println("PATH: " + fbdo.dataPath());
          Serial.println("TYPE: " + fbdo.dataType());
      }
      else
      {
          Serial.println("Failed to send Heartrate");
          Serial.println("REASON: " + fbdo.errorReason());
      }
}

if (Firebase.RTDB.getBool(&fbdo, "ControlHeight/status1")){ // Get door status (open\close) from the mobile app
  if (fbdo.dataType()  == "boolean"){
        doorr = fbdo.boolData();
          Serial.println(doorr);

  }}

   if  (Firebase.RTDB.getInt(&fbdo, "ControlHeight/height")){ // Get  minumum child heightlimit from the app
     distan = fbdo.intData();
        Serial.println("distan");
        Serial.println(distan);

   }
}}


void InitializeWifi()
{
  // Wifi Initialize ...
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("Connecting to Wi-Fi");

  while (WiFi.status() != WL_CONNECTED){
    Serial.print(".");
    delay(300);
  }

  Serial.println();
  Serial.print("Connected with IP: ");
  Serial.println(WiFi.localIP());
  Serial.println();
}



void SignUpToFirebase()
{
  /* Assign the api key (required) */
  config.api_key = API_KEY;

  /* Assign the RTDB URL (required) */
  config.database_url = DATABASE_URL;

  /* Sign up */
  if (Firebase.signUp(&config, &auth, "", ""))
  {
    Serial.println("ok");
    signupOK = true;
  }
  else
  {
    Serial.printf("%s\n", config.signer.signupError.message.c_str());
  }

  /* Assign the callback function for the long running token generation task */
  config.token_status_callback = tokenStatusCallback; //see addons/TokenHelper.h

  Firebase.begin(&config, &auth);
  Firebase.reconnectWiFi(true);
}



void loop()
{

delay(10);

}
