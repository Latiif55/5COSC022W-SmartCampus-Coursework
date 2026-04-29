package smartcampus.westminster.api.store;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;
import smartcampus.westminster.api.LinkedResourceNotFoundException;
import smartcampus.westminster.api.RoomNotEmptyException;
import smartcampus.westminster.api.SensorUnavailableException;
import smartcampus.westminster.api.model.Room;
import smartcampus.westminster.api.model.Sensor;
import smartcampus.westminster.api.model.SensorReading;

public class SmartCampusStore {
    private static final SmartCampusStore INSTANCE = new SmartCampusStore();

    private final ConcurrentMap<String, Room> rooms = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Sensor> sensors = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, List<SensorReading>> readings = new ConcurrentHashMap<>();

    private SmartCampusStore() {
        resetWithSeedData();
    }

    public static SmartCampusStore getInstance() {
        return INSTANCE;
    }

    public synchronized void resetWithSeedData() {
        rooms.clear();
        sensors.clear();
        readings.clear();

        createRoom(new Room("LIB-301", "Library Quiet Study", 40));
        createRoom(new Room("ENG-210", "Engineering Lab", 28));
        createSensor(new Sensor("TEMP-001", "Temperature", "ACTIVE", 21.5, "LIB-301"));
        createSensor(new Sensor("CO2-001", "CO2", "ACTIVE", 410.0, "LIB-301"));
        createSensor(new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "ENG-210"));
        addReading("TEMP-001", new SensorReading("READING-001", System.currentTimeMillis(), 21.5));
    }

    public Collection<Room> getRooms() {
        return new ArrayList<>(rooms.values());
    }

    public synchronized Room createRoom(Room room) {
        validateRoom(room);
        room.setSensorIds(room.getSensorIds() == null ? new ArrayList<>() : room.getSensorIds());
        rooms.put(room.getId(), room);
        return room;
    }

    public Room getRoom(String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) {
            throw new NotFoundException("Room '" + roomId + "' was not found.");
        }
        return room;
    }

    public synchronized void deleteRoom(String roomId) {
        Room room = getRoom(roomId);
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Room '" + roomId + "' cannot be deleted because active hardware is assigned to it.");
        }
        rooms.remove(roomId);
    }

    public Collection<Sensor> getSensors(String type) {
        if (type == null || type.isBlank()) {
            return new ArrayList<>(sensors.values());
        }

        String requestedType = type.trim().toLowerCase(Locale.ROOT);
        List<Sensor> filtered = new ArrayList<>();
        for (Sensor sensor : sensors.values()) {
            if (sensor.getType() != null && sensor.getType().toLowerCase(Locale.ROOT).equals(requestedType)) {
                filtered.add(sensor);
            }
        }
        return filtered;
    }

    public synchronized Sensor createSensor(Sensor sensor) {
        validateSensor(sensor);
        Room room = rooms.get(sensor.getRoomId());
        if (room == null) {
            throw new LinkedResourceNotFoundException("Sensor references roomId '" + sensor.getRoomId() + "', but that room does not exist.");
        }

        sensors.put(sensor.getId(), sensor);
        readings.putIfAbsent(sensor.getId(), Collections.synchronizedList(new ArrayList<>()));
        if (!room.getSensorIds().contains(sensor.getId())) {
            room.getSensorIds().add(sensor.getId());
        }
        return sensor;
    }

    public Sensor getSensor(String sensorId) {
        Sensor sensor = sensors.get(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor '" + sensorId + "' was not found.");
        }
        return sensor;
    }

    public List<SensorReading> getReadings(String sensorId) {
        getSensor(sensorId);
        List<SensorReading> sensorReadings = readings.get(sensorId);
        if (sensorReadings == null) {
            return new ArrayList<>();
        }
        synchronized (sensorReadings) {
            return new ArrayList<>(sensorReadings);
        }
    }

    public synchronized SensorReading addReading(String sensorId, SensorReading reading) {
        Sensor sensor = getSensor(sensorId);
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor '" + sensorId + "' is in MAINTENANCE and cannot accept new readings.");
        }
        if (reading == null) {
            throw new BadRequestException("Reading request body is required.");
        }
        if (reading.getId() == null || reading.getId().isBlank()) {
            reading.setId(UUID.randomUUID().toString());
        }
        if (reading.getTimestamp() <= 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        readings.putIfAbsent(sensorId, Collections.synchronizedList(new ArrayList<>()));
        readings.get(sensorId).add(reading);
        sensor.setCurrentValue(reading.getValue());
        return reading;
    }

    private void validateRoom(Room room) {
        if (room == null) {
            throw new BadRequestException("Room request body is required.");
        }
        if (room.getId() == null || room.getId().isBlank()) {
            throw new BadRequestException("Room id is required.");
        }
        if (room.getName() == null || room.getName().isBlank()) {
            throw new BadRequestException("Room name is required.");
        }
        if (room.getCapacity() <= 0) {
            throw new BadRequestException("Room capacity must be greater than zero.");
        }
    }

    private void validateSensor(Sensor sensor) {
        if (sensor == null) {
            throw new BadRequestException("Sensor request body is required.");
        }
        if (sensor.getId() == null || sensor.getId().isBlank()) {
            throw new BadRequestException("Sensor id is required.");
        }
        if (sensor.getType() == null || sensor.getType().isBlank()) {
            throw new BadRequestException("Sensor type is required.");
        }
        if (sensor.getStatus() == null || sensor.getStatus().isBlank()) {
            throw new BadRequestException("Sensor status is required.");
        }
        if (sensor.getRoomId() == null || sensor.getRoomId().isBlank()) {
            throw new BadRequestException("Sensor roomId is required.");
        }
    }
}
