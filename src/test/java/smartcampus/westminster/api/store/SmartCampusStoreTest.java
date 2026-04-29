package smartcampus.westminster.api.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartcampus.westminster.api.LinkedResourceNotFoundException;
import smartcampus.westminster.api.RoomNotEmptyException;
import smartcampus.westminster.api.SensorUnavailableException;
import smartcampus.westminster.api.model.Room;
import smartcampus.westminster.api.model.Sensor;
import smartcampus.westminster.api.model.SensorReading;

class SmartCampusStoreTest {
    private SmartCampusStore store;

    @BeforeEach
    void setUp() {
        store = SmartCampusStore.getInstance();
        store.resetWithSeedData();
    }

    @Test
    void roomWithSensorsCannotBeDeleted() {
        assertThrows(RoomNotEmptyException.class, () -> store.deleteRoom("LIB-301"));
    }

    @Test
    void emptyRoomCanBeDeleted() {
        store.createRoom(new Room("HALL-100", "Main Hall", 100));
        store.deleteRoom("HALL-100");

        assertThrows(javax.ws.rs.NotFoundException.class, () -> store.getRoom("HALL-100"));
    }

    @Test
    void sensorRequiresExistingRoom() {
        Sensor sensor = new Sensor("BAD-001", "CO2", "ACTIVE", 0.0, "MISSING");

        assertThrows(LinkedResourceNotFoundException.class, () -> store.createSensor(sensor));
    }

    @Test
    void sensorsCanBeFilteredByType() {
        Collection<Sensor> co2Sensors = store.getSensors("CO2");

        assertEquals(1, co2Sensors.size());
        assertEquals("CO2-001", co2Sensors.iterator().next().getId());
    }

    @Test
    void postingReadingUpdatesCurrentValue() {
        store.addReading("TEMP-001", new SensorReading(null, 0, 23.7));

        assertEquals(23.7, store.getSensor("TEMP-001").getCurrentValue());
        assertTrue(store.getReadings("TEMP-001").size() >= 2);
    }

    @Test
    void maintenanceSensorRejectsReadings() {
        SensorReading reading = new SensorReading(null, 0, 1.0);

        assertThrows(SensorUnavailableException.class, () -> store.addReading("OCC-001", reading));
    }
}
