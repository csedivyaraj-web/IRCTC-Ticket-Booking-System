package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class TrainService{
    private List<Train> trainList;
    private ObjectMapper objectMapper = new ObjectMapper();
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
}
