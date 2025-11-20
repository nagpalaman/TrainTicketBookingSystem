package com.aman.Services;

import com.aman.Entities.Train;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.text.html.Option;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TrainService {
    static final String TRAIN_PATH = "app/src/main/java/com.aman/localDb/trains.json";
    static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private List<Train> trainList;
    public TrainService() throws IOException {
        loadTrains();
    }

    public void loadTrains()throws IOException {
        File trainFile = new File(TRAIN_PATH);
        trainList = OBJECT_MAPPER.readValue(trainFile, new TypeReference<List<Train>>() {
        });
    }

    public List<Train> searchTrains(String source, String destination) {
        return trainList.stream().filter(train -> validTrain(train,source,destination)).collect(Collectors.toList());

    }

    private boolean validTrain(Train train, String source, String destination) {
        List<String> stationOrder = train.getStations();
        int sourceIndex = stationOrder.indexOf(source.toLowerCase());
        int destinationIndex = stationOrder.indexOf(destination.toLowerCase());

        return sourceIndex!=-1 && destinationIndex!=-1 && sourceIndex<destinationIndex;
    }


    public void addTrain(Train newTrain) {

    }
}
