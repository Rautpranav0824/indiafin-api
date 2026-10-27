package com.pranav.indiafin_api.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PincodeCoordinateTest {

    @Test
    void acceptsRealIndianCoordinates() {
        assertTrue(PincodeService.isPlausibleIndiaCoordinate(19.3638689, 79.5376658)); // Telangana
        assertTrue(PincodeService.isPlausibleIndiaCoordinate(11.62, 92.73));           // Port Blair
        assertTrue(PincodeService.isPlausibleIndiaCoordinate(10.57, 72.64));           // Kavaratti
    }

    @Test
    void rejectsPlaceholderAndOutOfCountryValues() {
        assertFalse(PincodeService.isPlausibleIndiaCoordinate(1.0, 1.0));              // placeholder in dataset
        assertFalse(PincodeService.isPlausibleIndiaCoordinate(-33.8, 151.2));          // Sydney
    }

    @Test
    void rejectsMissingAndNonNumericValues() {
        assertFalse(PincodeService.isPlausibleIndiaCoordinate(null, 78.0));
        assertFalse(PincodeService.isPlausibleIndiaCoordinate(28.4, null));
        assertFalse(PincodeService.isPlausibleIndiaCoordinate(Double.NaN, 78.0));
    }

    @Test
    void loaderStillServesKnownPincode() throws Exception {
        PincodeService service = new PincodeService();
        service.peek();
        assertTrue(service.find("504273").isPresent());
    }
}
