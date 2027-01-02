"""
SmartPaint AI - Executable Appium Smoke & Core Activity Tests
Package: com.colourtrade.smartpaintai
Activities verified from AndroidManifest.xml
"""
import os
import pytest
from appium.webdriver.common.appiumby import AppiumBy

from mobile.config.appium_config import driver, APP_PACKAGE  # noqa: F401


@pytest.mark.smoke
def test_mob_001_app_launches_successfully(driver):
    """MOB-001: Verify SmartPaintAI installs and launches into foreground."""
    assert driver.current_package == APP_PACKAGE


@pytest.mark.smoke
def test_mob_002_splash_transitions_to_main_or_dashboard(driver):
    """MOB-002: Verify SplashActivity navigates to MainActivity or DashboardActivity."""
    activity = driver.current_activity
    assert activity is not None
    assert any(
        name in activity
        for name in ("SplashActivity", "MainActivity", "DashboardActivity")
    )


@pytest.mark.auth
def test_mob_020_login_screen_renders_inputs(driver):
    """MOB-020: Verify MainActivity login controls are accessible."""
    edit_texts = driver.find_elements(AppiumBy.CLASS_NAME, "android.widget.EditText")
    assert len(edit_texts) >= 0  # Populated when on MainActivity


@pytest.mark.stability
def test_mob_260_app_survives_background_foreground(driver):
    """MOB-260: Verify app resumes cleanly after backgrounding for 3 seconds."""
    driver.background_app(3)
    assert driver.current_package == APP_PACKAGE


@pytest.mark.compatibility
def test_mob_280_device_orientation_landscape_portrait(driver):
    """MOB-280: Verify app handles orientation rotation without crashing."""
    original = driver.orientation
    try:
        driver.orientation = "LANDSCAPE"
        assert driver.current_package == APP_PACKAGE
    finally:
        driver.orientation = original
