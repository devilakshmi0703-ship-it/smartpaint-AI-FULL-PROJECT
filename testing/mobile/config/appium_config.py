# SmartPaint AI Android Mobile Automation (Appium + Python/Pytest)
# Requires: Appium 2.x + UiAutomator2 driver + Android Emulator/Device + debug APK

import os
import pytest
from appium import webdriver
from appium.options.android import UiAutomator2Options
from appium.webdriver.common.appiumby import AppiumBy

APPIUM_URL = f"http://{os.getenv('APPIUM_HOST', '127.0.0.1')}:{os.getenv('APPIUM_PORT', '4723')}"
APP_PACKAGE = os.getenv("ANDROID_APP_PACKAGE", "com.colourtrade.smartpaintai")
APP_ACTIVITY = os.getenv("ANDROID_APP_ACTIVITY", ".SplashActivity")
APK_PATH = os.getenv("ANDROID_APK_PATH", "")


def build_options() -> UiAutomator2Options:
    options = UiAutomator2Options()
    options.platform_name = "Android"
    options.automation_name = "UiAutomator2"
    options.device_name = os.getenv("ANDROID_DEVICE_NAME", "emulator-5554")
    options.app_package = APP_PACKAGE
    options.app_activity = APP_ACTIVITY
    options.no_reset = True
    options.new_command_timeout = 120
    if APK_PATH and os.path.exists(APK_PATH):
        options.app = os.path.abspath(APK_PATH)
    return options


@pytest.fixture(scope="module")
def driver():
    drv = webdriver.Remote(APPIUM_URL, options=build_options())
    drv.implicitly_wait(8)
    yield drv
    drv.quit()
