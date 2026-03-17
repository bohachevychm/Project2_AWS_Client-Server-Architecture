package de.tub.impl;

import de.tub.BookRatingGrpc;
import de.tub.Books;
import de.tub.ReadBooksServiceGrpc;
import de.tub.ReadBooks;

import de.tub.grpc.auth.AuthEncoder;
import io.grpc.*;
import io.grpc.stub.StreamObserver;

import java.util.ArrayList;
import java.util.List;

import static de.tub.ReadBooks.RequestType.Show_All_Books;

public class ReadBooksServer {

    private Server server;

    static final String targetServer2 = "141.23.71.222:60002";
    static final String isisEmail = "bohachevych@campus.tu-berlin.de";
    static final String isisMatrikelNr = "0501157";
    static final String authString = AuthEncoder.generateAuthString(isisEmail, isisMatrikelNr);

    public void start() throws Exception {
        server = ServerBuilder
                .forPort(8080)
                .addService(new ReadBooksServiceImpl())
                .build()
                .start();
        System.out.println("Server started on port 8080");
    }

        static class ReadBooksServiceImpl extends ReadBooksServiceGrpc.ReadBooksServiceImplBase {
        @Override
        public void showAllBooksService(ReadBooks.Show_All_Books_Request request, StreamObserver<ReadBooks.Show_All_Books_Response> responseObserver) {
            //ReadBooks.RequestType type = request.getRequestType();
            //System.out.println("Received requestType: " + type);

            boolean success = true;


            if (request.getRequestType() == Show_All_Books){

                ManagedChannel channel = Grpc.newChannelBuilder(targetServer2, InsecureChannelCredentials.create())
                        .build();
                BookRatingGrpc.BookRatingBlockingStub stub = BookRatingGrpc.newBlockingStub(channel);
                Books.AllBooksRequest req = Books.AllBooksRequest.newBuilder()
                        .setAuth(authString)
                        .build();
                try {
                    Books.AllBooksResponse res = stub.getAllBooks(req);
                    List<String> allBooks = res.getBookTitlesList().stream().toList();
                    allBooks = allBooks.stream().sorted().toList();

                    ReadBooks.Show_All_Books_Response response = ReadBooks.Show_All_Books_Response.newBuilder()
                            .setSuccess(success)
                            .addAllBooks(allBooks)
                            .build();
                    responseObserver.onNext(response);
                    responseObserver.onCompleted();
                }catch (StatusRuntimeException sre){
                    System.err.printf("RPC failed with status %s: %s%n", sre.getStatus(), sre.getMessage());
                    sre.printStackTrace();
                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        }

        @Override
        public void searchABook(ReadBooks.Search_A_Book_Request request, StreamObserver<ReadBooks.Search_A_Book_Response> responseObserver) {
           // ReadBooks.RequestType type = request.getRequestType();
            //System.out.println("Received requestType: " + type);

            boolean success = false;

            ManagedChannel channel = Grpc.newChannelBuilder(targetServer2, InsecureChannelCredentials.create())
                    .build();
            BookRatingGrpc.BookRatingBlockingStub stub = BookRatingGrpc.newBlockingStub(channel);
            Books.AllBooksRequest req = Books.AllBooksRequest.newBuilder()
                    .setAuth(authString)
                    .build();

            try {
                Books.AllBooksResponse res = stub.getAllBooks(req);
                List<String> allBooks = res.getBookTitlesList().stream().toList();
                allBooks = allBooks.stream().sorted().toList();
                List<String> searchResults = new ArrayList<>();
                for (String book : allBooks){
                    if (book.contains(request.getSearchInput())){
                        success = true;
                        searchResults.add(book);
                    }
                }

                ReadBooks.Search_A_Book_Response response = ReadBooks.Search_A_Book_Response.newBuilder()
                        .setSuccess(success)
                        .addAllSearchResults(searchResults)
                        .build();
                responseObserver.onNext(response);
                responseObserver.onCompleted();
            }catch (StatusRuntimeException sre){
                System.err.printf("RPC failed with status %s: %s%n", sre.getStatus(), sre.getMessage());
                sre.printStackTrace();
            }catch (Exception e){
                e.printStackTrace();
            }

        }
        @Override
        public void getBookInfo(ReadBooks.Get_Book_Info_Request request, StreamObserver<ReadBooks.Get_Book_Info_Response> responseObserver) {
            //ReadBooks.RequestType type = request.getRequestType();
            //System.out.println("Received requestType: " + type);

            boolean success = true;

            ManagedChannel channel = Grpc.newChannelBuilder(targetServer2, InsecureChannelCredentials.create())
                    .build();
            BookRatingGrpc.BookRatingBlockingStub stub = BookRatingGrpc.newBlockingStub(channel);
            Books.BookInfoRequest req = Books.BookInfoRequest.newBuilder()
                    .setAuth(authString)
                    .setBookTitle(request.getBook())
                    .build();
            try{
                Books.BookInfoResponse res = stub.getBookInfo(req);
                ReadBooks.Get_Book_Info_Response response = ReadBooks.Get_Book_Info_Response.newBuilder()
                        .setSucces(success)
                        .setBookTitle(res.getBookTitle())
                        .setAuthor(res.getAuthor())
                        .setYear(res.getYear())
                        .setPages(res.getPages())
                        .setAverageRating(res.getAverageRating())
                        .build();
                responseObserver.onNext(response);
                responseObserver.onCompleted();
            }catch (StatusRuntimeException sre){
                System.err.printf("RPC failed with status %s: %s%n", sre.getStatus(), sre.getMessage());
                sre.printStackTrace();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        @Override
        public void rateABook(ReadBooks.Rate_A_Book_Request request, StreamObserver<ReadBooks.Rate_A_Book_Response> responseObserver) {

            ManagedChannel channel = Grpc.newChannelBuilder(targetServer2, InsecureChannelCredentials.create())
                    .build();
            BookRatingGrpc.BookRatingBlockingStub stub = BookRatingGrpc.newBlockingStub(channel);

            Books.RatingRequest req = Books.RatingRequest.newBuilder()
                    .setAuth(authString)
                    .setBookTitle(request.getBookTitle())
                    .setRating(request.getRating())
                    .build();

            try{

                Books.RatingResponse res = stub.rateBook(req);

                boolean pon = true;

                if (request.getRating() < res.getAverageRating()){
                    pon = false;
                }

                ReadBooks.Rate_A_Book_Response response= ReadBooks.Rate_A_Book_Response.newBuilder()
                        .setBookTitle(res.getBookTitle())
                        .setPositivNegativeRating(pon)
                        .setNewAvarageRating(res.getAverageRating())
                        .build();

                responseObserver.onNext(response);
                responseObserver.onCompleted();
            }catch (StatusRuntimeException sre){
                System.err.printf("RPC failed with status %s: %s%n", sre.getStatus(), sre.getMessage());
                sre.printStackTrace();
            }catch (Exception e){
                e.printStackTrace();
            }
        }

    }
}
