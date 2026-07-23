#include <STM32FreeRTOS.h>

#ifndef LED_BUILTIN
#define LED_BUILTIN PC13
#endif

TaskHandle_t BlinkTaskHandle = NULL;
TaskHandle_t PrintTaskHandle = NULL;

void vBlinkTask(void *pvParameters);
void vPrintTask(void *pvParameters);

// Setup peripherals, serial port, and create FreeRTOS tasks
void setup() {
  Serial.begin(115200);
  while (!Serial) {
    ;
  }
  
  Serial.println(F("========================================"));
  Serial.println(F("  STM32F411CEU6 FreeRTOS Demo Startup   "));
  Serial.println(F("========================================"));

  pinMode(LED_BUILTIN, OUTPUT);
  digitalWrite(LED_BUILTIN, HIGH);

  xTaskCreate(
    vBlinkTask,
    "BlinkTask",
    128,
    NULL,
    1,
    &BlinkTaskHandle
  );

  xTaskCreate(
    vPrintTask,
    "PrintTask",
    256,
    NULL,
    2,
    &PrintTaskHandle
  );

  vTaskStartScheduler();

  Serial.println(F("Error: Insufficient RAM to start FreeRTOS Scheduler!"));
  while (1) {
    digitalWrite(LED_BUILTIN, !digitalRead(LED_BUILTIN));
    delay(100);
  }
}

// Unused in FreeRTOS as the scheduler controls the execution flow
void loop() {
}

// Task that periodically toggles the built-in LED
void vBlinkTask(void *pvParameters) {
  (void) pvParameters;

  for (;;) {
    digitalWrite(LED_BUILTIN, LOW);
    vTaskDelay(pdMS_TO_TICKS(500));
    
    digitalWrite(LED_BUILTIN, HIGH);
    vTaskDelay(pdMS_TO_TICKS(500));
  }
}

// Task that periodically reads the system tick count and prints diagnostic info
void vPrintTask(void *pvParameters) {
  (void) pvParameters;

  for (;;) {
    TickType_t xTickCount = xTaskGetTickCount();
    uint32_t uptimeSeconds = xTickCount / configTICK_RATE_HZ;

    Serial.print(F("[SYS] Uptime: "));
    Serial.print(uptimeSeconds);
    Serial.print(F("s | Free Heap: "));
    Serial.print(xPortGetFreeHeapSize());
    Serial.println(F(" bytes"));

    vTaskDelay(pdMS_TO_TICKS(2000));
  }
}
