package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class TrainService{
    private List<Train> trainList;
    private ObjectMapper objectMapper = new ObjectMapper()
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);


    private String TRAIN_PATH = "app/src/main/java/ticket/booking/localDb/trains.json";

    public TrainService() throws IOException
    {
        File trainsFile = new File(TRAIN_PATH);
        trainList = objectMapper.readValue(trainsFile, new TypeReference<List<Train>>() {});
    }

    public List<Train> searchTrain(String source ,String dest)
    {
        List<Train> resultingTrains = trainList.stream().filter(train -> validTrain(train , source ,dest)).collect(Collectors.toUnmodifiableList());
        return resultingTrains;
    }


    private boolean validTrain(Train train , String source , String dest)
    {
        List<String> stationOrder = train.getStations();

        int sourceIndex = stationOrder.indexOf(source.toLowerCase());
        int destIndex = stationOrder.indexOf(dest.toLowerCase());

        return sourceIndex != -1 && destIndex != -1 && sourceIndex < destIndex;
    }

    public List<List<Integer>> getSeats(String trainId)
    {
        return trainList.stream()
                .filter(train -> train.getTrainId().equals(trainId))
                .map(Train::getSeats) // shorter way for .map(train -> train.getseats())
                .findFirst()
                .orElse(new java.util.ArrayList<>());
    }

    public boolean bookSeat(String trainId, int row, int seat) throws IOException
    {
        List<List<Integer>> seats = getSeats(trainId);

        if (row < 0 || row >= seats.size() || seat < 0 || seat >= seats.get(row).size()
                || seats.get(row).get(seat) != 0)
        {
            return false;
        }

        seats.get(row).set(seat, 1);
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(TRAIN_PATH), trainList);
        return true;
    }

    public boolean freeSeat(String trainId, int row, int seat) throws IOException
    {
        for (Train train : trainList)
        {
            if (train.getTrainId().equals(trainId))
            {
                List<List<Integer>> seats = train.getSeats();

                if (row < 0 || row >= seats.size() || seat < 0 || seat >= seats.get(row).size())
                {
                    return false;
                }

                seats.get(row).set(seat, 0);
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(TRAIN_PATH), trainList);
                return true;
            }
        }
        return false;
    }

    public boolean addTrain(Train train) throws IOException
    {
        boolean exists = trainList.stream()
                .anyMatch(t -> t.getTrainId().equalsIgnoreCase(train.getTrainId()));

        if (exists) return false;

        trainList.add(train);
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(TRAIN_PATH), trainList);
        return true;
    }

    public List<Train> getAllTrains()
    {
        return trainList;
    }

    // a null value means "keep the old one"
    public boolean updateTrain(String trainId, String trainNo,
                               String station, String time) throws IOException
    {
        for (Train train : trainList)
        {
            if (!train.getTrainId().equalsIgnoreCase(trainId)) continue;

            if (trainNo != null) train.setTrainNo(trainNo);

            if (station != null)
            {
                if (!train.getStationTimes().containsKey(station)) return false;
                train.getStationTimes().put(station, time);
            }

            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(TRAIN_PATH), trainList);
            return true;
        }
        return false;
    }

    public boolean hasBookedSeats(String trainId)
    {
        return trainList.stream()
                .filter(train -> train.getTrainId().equalsIgnoreCase(trainId))
                .flatMap(train -> train.getSeats().stream())
                .anyMatch(row -> row.contains(1));
    }

    public boolean removeTrain(String trainId) throws IOException
    {
        if (!trainList.removeIf(train -> train.getTrainId().equalsIgnoreCase(trainId))) return false;

        objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(TRAIN_PATH), trainList);
        return true;
    }
}
