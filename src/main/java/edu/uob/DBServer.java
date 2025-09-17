package edu.uob;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.util.*;

public class DBServer {
    private static final char END_OF_TRANSMISSION = 4;
    private static String storageFolderPath;

    String usedDatabase;
    ArrayList<Database> databases;
    Tokeniser tokeniser;
    CommandHandler comHand;
    ConditionHandler condHand;
    ConditionParser condParse;
    Parser parser;

    public static void main(String args[]) throws IOException {
        DBServer server = new DBServer();
        server.blockingListenOn(8888);
    }


    public DBServer() {
        storageFolderPath = Paths.get("databases").toAbsolutePath().toString();
        try {
            // Create the database storage folder if it doesn't already exist !
            Files.createDirectories(Paths.get(storageFolderPath));
        } catch(IOException ioe) {
            System.out.println("Can't seem to create database storage folder " + storageFolderPath);
        }
    }


    public String handleCommand(String command) throws IOException{
        // TODO implement your server logic here
        if (databases == null) databases = new ArrayList<Database>();
        tokeniser = new Tokeniser(command);
        parser = new Parser();
        comHand = new CommandHandler();
        condHand = new ConditionHandler();
        condParse = new ConditionParser();
        if (!tokeniser.getToken(tokeniser.getTokens().size()-1).equals(";")) {
            return "[ERROR] no semicolon at end of command";
        }

        switch(tokeniser.getToken(0).toLowerCase()) {
            case "use":
                try{return comHand.useCommand(this);}
                catch(Exception e){return "[ERROR] unable to use";}
            case "create":
                try{return comHand.createCommand(this);}
                catch(Exception e){return "[ERROR] unable to create";}
            case "insert":
                try{return comHand.insertCommand(this);}
                catch(Exception e){return "[ERROR] unable to insert";}
            case "drop":
                try{return comHand.dropCommand(this);}
                catch(Exception e){return "[ERROR] unable to drop";}
            case "alter":
                try{return comHand.alterCommand(this);}
                catch(Exception e){return "[ERROR] unable to alter";}
            case "join":
                try{return comHand.joinCommand(this);}
                catch(Exception e){return "[ERROR] unable to join";}
            case "delete":
                try{return comHand.deleteCommand(this);}
                catch(Exception e){return "[ERROR] unable to delete";}
            case "select":
                try{
                    return comHand.selectCommand(this);
                }
                catch(Exception e){return "[ERROR] unable to select";}
            case "update":
               try{return comHand.updateCommand(this);}
               catch(Exception e){return "[ERROR] unable to update";}
            default: return "[ERROR] invalid command";
        }
    }



    public void blockingListenOn(int portNumber) throws IOException {
        try (ServerSocket s = new ServerSocket(portNumber)) {
            System.out.println("Server listening on port " + portNumber);
            while (!Thread.interrupted()) {
                try {
                    blockingHandleConnection(s);
                } catch (IOException e) {
                    System.err.println("Server encountered a non-fatal IO error:");
                    e.printStackTrace();
                    System.err.println("Continuing...");
                }
            }
        }
    }

    private void blockingHandleConnection(ServerSocket serverSocket) throws IOException {
        try (Socket s = serverSocket.accept();
        BufferedReader reader = new BufferedReader(new InputStreamReader(s.getInputStream()));
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(s.getOutputStream()))) {

            System.out.println("Connection established: " + serverSocket.getInetAddress());
            while (!Thread.interrupted()) {
                String incomingCommand = reader.readLine();
                System.out.println("Received message: " + incomingCommand);
                String result = handleCommand(incomingCommand);
                writer.write(result);
                writer.write("\n" + END_OF_TRANSMISSION + "\n");
                writer.flush();
            }
        }
    }

    public Database findUsed(){
        for (Database database : databases) {
            if (database.name.toLowerCase().equals(usedDatabase)) {
                return database;
            }
        }
        File tempFile = new File(storageFolderPath + File.separator + usedDatabase);
        Database tempDatabase = new Database(usedDatabase, tempFile, storageFolderPath);
        databases.add(tempDatabase);
        return tempDatabase;
    }

    public boolean databaseExists(String databaseName){
        File tempFile = new File(storageFolderPath + File.separator + databaseName);
        return tempFile.exists();
    }

    public boolean createDatabase(String databaseName){
        File databaseLocation = new File(storageFolderPath + File.separator + databaseName);
        if (databaseLocation.mkdir()){
            databases.add(new Database(databaseName, databaseLocation, storageFolderPath));
            return true;
        }
        else return false;
    }

    public boolean dropDatabase(String databaseName){
        for (Database database : databases){
            if (database.name.equals(databaseName)){
                if (database.location.listFiles() != null) {
                    for (File file : database.location.listFiles()) {
                        if (!file.delete()) return false;
                    }
                }
                if (database.location.delete()){
                    databases.remove(database);
                    return true;
                }
            }
        }
        return false;
    }

    public ArrayList<String> getTokens(){
        return tokeniser.getTokens();
    }
    public String getToken(int index){
        return tokeniser.getToken(index);
    }

    public void setUsedDatabase(String databaseName){
        usedDatabase = databaseName;
    }

    public String getUsedDatabase(){
        return usedDatabase;
    }

    public static String getStorageFolderPath(){
        return storageFolderPath;
    }
}
