package de.tub.impl;

import de.tub.ReadBooks;
import de.tub.ReadBooksServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;


import java.util.Scanner;

import static de.tub.ReadBooks.RequestType.*;

public class ReadBooksClient {

        public void start(){

            ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 8080).usePlaintext().build();

            ReadBooksServiceGrpc.ReadBooksServiceBlockingStub stub = ReadBooksServiceGrpc.newBlockingStub(channel);

            while (true) {

                ReadBooks.RequestType requestType = getOperation();

                if  ( requestType == null ){
                    System.out.println("Wrong input! Please enter a valid operation");
                    continue;
                }

                if (requestType == Exit_Request) {
                    break;
                }

                switch (requestType) {
                    case Show_All_Books -> Show_All_Books_operation(stub);
                    case Search_A_Book -> Search_A_Book_operation(stub);
                    case Get_Book_Info -> Get_Book_Info_operation(stub);
                    case Rate_A_Book -> Rate_A_Book_operation(stub);
                }

            }

            channel.shutdown();
            System.out.println("Client shut down");
        }

        public ReadBooks.RequestType getOperation (){

            Scanner scanner = new Scanner(System.in);

            System.out.println("Please enter the operation (0-4) : ");
            System.out.println("0. Exit: ");
            System.out.println("1. Show all available books ");
            System.out.println("2. Lookup book ");
            System.out.println("3. Info about a book ");
            System.out.println("4. Rate a book ");

            String operation = scanner.nextLine();

            return switch (operation) {
                case "0" -> Exit_Request;
                case "1" -> Show_All_Books;
                case "2" -> Search_A_Book;
                case "3" -> Get_Book_Info;
                case "4" -> Rate_A_Book;
                default -> null;
            };
        }

        public void Show_All_Books_operation(ReadBooksServiceGrpc.ReadBooksServiceBlockingStub stub){
            //returns all books sorted
            try {
                ReadBooks.Show_All_Books_Request request = ReadBooks.Show_All_Books_Request.newBuilder()
                        .setRequestType(Show_All_Books)
                        .build();

                ReadBooks.Show_All_Books_Response response = stub.showAllBooksService(request);

                System.out.println("Client received: success = " + response.getSuccess());
                for(int i=0; i < response.getBooksList().size(); i++) {
                    System.out.println(response.getBooks(i));
                }
            }catch (StatusRuntimeException sre){
                System.err.printf("RPC failed with status %s: %s%n", sre.getStatus(), sre.getMessage());
                sre.printStackTrace();
            }catch (Exception e){
                e.printStackTrace();
            }
        }

        public void Search_A_Book_operation(ReadBooksServiceGrpc.ReadBooksServiceBlockingStub stub){
            //returns all books that contain the search term
            Scanner scanner = new Scanner(System.in);
            System.out.println("Please enter the book name : ");
            String bookSearchInput = scanner.nextLine();
            try {
                ReadBooks.Search_A_Book_Request request = ReadBooks.Search_A_Book_Request.newBuilder()
                        .setRequestType(Search_A_Book)
                        .setSearchInput(bookSearchInput)
                        .build();

                ReadBooks.Search_A_Book_Response response = stub.searchABook(request);

                System.out.println("Client received: success = " + response.getSuccess());

                    if (response.getSearchResultsCount() > 0) {
                        System.out.println(" Here are all the results that satisfy the search:");
                        for (int i = 0; i < response.getSearchResultsCount(); i++) {
                            System.out.println(response.getSearchResults(i));
                        }

                    } else {
                        System.out.println("No results found");
                    }

            }catch (StatusRuntimeException sre){
                System.err.printf("RPC failed with status %s: %s%n", sre.getStatus(), sre.getMessage());
                sre.printStackTrace();
            }catch (Exception e){
                e.printStackTrace();
            }

        }

        public void Get_Book_Info_operation(ReadBooksServiceGrpc.ReadBooksServiceBlockingStub stub){
            //returns Info on a selected book
            Scanner scanner = new Scanner(System.in);
            System.out.println("Please enter the book name : ");
            String bookSearchInput = scanner.nextLine();
            try {
                ReadBooks.Search_A_Book_Request request1 = ReadBooks.Search_A_Book_Request.newBuilder()
                        .setRequestType(Get_Book_Info)
                        .setSearchInput(bookSearchInput)
                        .build();

                ReadBooks.Search_A_Book_Response response = stub.searchABook(request1);

                System.out.println("Client received: success = " + response.getSuccess());

                if (response.getSearchResultsCount() > 0) {
                    int book = 0;
                    System.out.println("Please select the book");
                    for (int i = 0; i < response.getSearchResultsCount(); i++) {
                        System.out.println(i + ". " + response.getSearchResults(i));
                    }
                    int input = 0;
                    while (true) {
                        System.out.print("Enter an integer: ");
                        String line = scanner.nextLine();

                        try {
                            input = Integer.parseInt(line);
                            if(input >= 0 && input<=response.getSearchResultsCount()) {
                                break;
                            }else{
                                System.out.println("Invalid input! Please select a book from the list!");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid input. Please enter a valid integer.");
                        }
                    }
                    ReadBooks.Get_Book_Info_Request request2 = ReadBooks.Get_Book_Info_Request.newBuilder()
                            .setRequestType(Get_Book_Info)
                            .setBook(response.getSearchResults(input))
                            .build();

                    ReadBooks.Get_Book_Info_Response response2 = stub.getBookInfo(request2);

                    if (response2.getSucces()){
                        System.out.println("Here are all the infos about " + response.getSearchResults(input) + ":");
                        System.out.println("Book: "  + response2.getBookTitle());
                        System.out.println("Author: "  + response2.getAuthor());
                        System.out.println("Release year: " + response2.getYear());
                        System.out.println("Pages: " + response2.getPages());
                        System.out.println("Average Rating: " + response2.getAverageRating());
                    }


                }else{
                    System.out.println("No results found");
                }
            }catch (StatusRuntimeException sre){
                System.err.printf("RPC failed with status %s: %s%n", sre.getStatus(), sre.getMessage());
                sre.printStackTrace();
            }catch (Exception e){
                e.printStackTrace();
            }

        }
        public void Rate_A_Book_operation(ReadBooksServiceGrpc.ReadBooksServiceBlockingStub stub) {
            //rates a book returns new rating and whether it was higher than average
            Scanner scanner = new Scanner(System.in);
            System.out.println("Please enter the book name : ");
            String bookSearchInput = scanner.nextLine();
            try {
                ReadBooks.Search_A_Book_Request request1 = ReadBooks.Search_A_Book_Request.newBuilder()
                        .setRequestType(Get_Book_Info)
                        .setSearchInput(bookSearchInput)
                        .build();

                ReadBooks.Search_A_Book_Response response = stub.searchABook(request1);

                System.out.println("Client received: success = " + response.getSuccess());

                if (response.getSearchResultsCount() > 0) {
                    int book = 0;
                    System.out.println("Please select the book");
                    for (int i = 0; i < response.getSearchResultsCount(); i++) {
                        System.out.println(i + ". " + response.getSearchResults(i));
                    }
                    int input = 0;
                    while (true) {
                        System.out.print("Enter an integer: ");
                        String line = scanner.nextLine();

                        try {
                            input = Integer.parseInt(line);
                            if (input >= 0 && input <= response.getSearchResultsCount()) {
                                break;
                            } else {
                                System.out.println("Invalid input! Please select a book from the list!");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid input. Please enter a valid integer.");
                        }
                    }

                    int rating = 0;
                    System.out.println("Please rate the book from 1 to 10");
                    while (true) {
                        System.out.print("Enter an integer: ");
                        String line = scanner.nextLine();

                        try {
                            rating = Integer.parseInt(line);
                            if (rating > 0 && rating <= 10) {
                                break;
                            } else {
                                System.out.println("Invalid input! Please put a number between 1 and 10!");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid input. Please enter a valid integer.");
                        }
                    }


                    ReadBooks.Rate_A_Book_Request request2 = ReadBooks.Rate_A_Book_Request.newBuilder()
                            .setBookTitle(response.getSearchResults(input))
                            .setRating(rating)
                            .build();

                    ReadBooks.Rate_A_Book_Response response2 = stub.rateABook(request2);

                    if(response2.getPositivNegativeRating()){
                        System.out.println("Thank you for your positive rating of " + response2.getBookTitle() + "!");
                        System.out.println("New average rating is: " + response2.getNewAvarageRating());
                    }else{
                        System.out.println("Negative rating huh? How many books did you write?");
                        System.out.println("New average rating thanks to your rate is: " + response2.getNewAvarageRating() + " Live with that" );
                    }
                }
            }catch (StatusRuntimeException sre){
                System.err.printf("RPC failed with status %s: %s%n", sre.getStatus(), sre.getMessage());
                sre.printStackTrace();
            }catch (Exception e){
                e.printStackTrace();
            }
        }


}
