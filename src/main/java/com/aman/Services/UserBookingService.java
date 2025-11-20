package com.aman.Services;

import com.aman.Entities.Ticket;
import com.aman.Entities.Train;
import com.aman.Entities.User;
import com.aman.utils.UserServiceUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserBookingService {
    private User user;
    private final String USERS_PATH = "app/src/main/java/com.aman/localDb/users.json";
    private List<User> userList;
    //use for serializtion (putting object in users.json) and deserialize
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public UserBookingService(User user) throws IOException {
        this.user = user;
        loadUserListFromFile();
        loginUser();
//        File users = new File(USERS_PATH);//read the plain text from users.json
//        userList = OBJECT_MAPPER.readValue(users, new TypeReference<List<User>>() {
//        });//mapping it in userList
//        //typeRegerence is use to cast the List<> into user at runtime

    }

    public UserBookingService() throws IOException{
        loadUserListFromFile();
    }

    public void loadUserListFromFile() throws IOException {
        File users = new File(USERS_PATH);
        userList = OBJECT_MAPPER.readValue(users, new TypeReference<List<User>>() {
        });
    }

    public boolean loginUser(){
        Optional<User> foundUser = userList.stream().filter(user1 -> {
            return user1.getName().equalsIgnoreCase(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(),user1.getHashedPassword());}).findFirst();
        return foundUser.isPresent();
    }

    public boolean signUp(User user1){
        try{
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        }catch(IOException ex){
            return Boolean.FALSE;
        }
    }

    private void saveUserListToFile()throws IOException {
        File usersFile = new File(USERS_PATH);
        OBJECT_MAPPER.writeValue(usersFile,userList);//serialization
    }

    public void fetchBooking(){
        user.printTickets();
    }

    public Boolean cancelBooking(String ticketId) throws IOException {
        List<Ticket> ticketsBooked = user.getTicketsBooked();
       Optional<Ticket> tick =  ticketsBooked.stream().filter(ticket->{
              return ticket.getTicketId().equals(ticketId);
        }).findFirst();

       if(tick.isPresent()){
           ticketsBooked.remove(tick.get());
           System.out.println("Ticket with id "+ticketId+"deleted successfully!");
           saveUserListToFile();
           return Boolean.TRUE;
       }
       System.out.println("Ticket with id "+ticketId+"does not exist");
       return Boolean.FALSE;
    }

    public List<Train> getTrains(String source,String destination){
        try{
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source,destination);
        }catch(IOException ex){
            System.out.println("No trains found according to info given");
            return new ArrayList<>();
        }

    }

    public List<List<Integer>> fetchSeats(Train trainSelectedForBooking) throws IOException {
        return trainSelectedForBooking.getSeats();
    }

    public Boolean bookTrainSeat(Train trainSelectedForBooking, int row, int seat) {
        try{
            TrainService trainService = new TrainService();
            List<List<Integer>> trainSeats = trainSelectedForBooking.getSeats();
            if(row>=0 && row<trainSeats.size() && seat>=0 && seat<trainSeats.get(row).size()){
                if(trainSeats.get(row).get(seat)==0){
                    trainSeats.get(row).set(seat,1);
                    trainSelectedForBooking.setSeats(trainSeats);
                    trainService.addTrain(trainSelectedForBooking);
                    return true;
                }else{
                    return false;
                }
            }else{
                return false;
            }
        }catch(IOException ex){
            return Boolean.FALSE;
        }
    }
}
