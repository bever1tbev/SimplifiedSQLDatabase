package edu.uob;

import java.io.IOException;
import java.util.*;

public class CommandHandler {
    public CommandHandler(){
    }

    public String useCommand(DBServer server){
        if (!server.parser.parseUse(server.getTokens())) return "[ERROR] invalid syntax";
        if (!server.databaseExists(server.getToken(1))) return "[ERROR] cannot find database ";
        server.setUsedDatabase(server.getToken(1).toLowerCase());
        return "[OK]";
    }

    public String createCommand(DBServer server) throws IOException {
        String fileType = server.getToken(1);
        String fileName = server.getToken(2).toLowerCase();
        if (!server.parser.parseCreate(server.getTokens())) return "[ERROR] invalid syntax";
        if (!server.parser.validName(fileName)) return "[ERROR] keyword or symbol used";
        if (fileType.equals("database")) {
            if (!server.createDatabase(fileName)) return "[ERROR] database already exists";
        }
        else if (fileType.equals("table")){
            if (server.getUsedDatabase() == null) return "[ERROR] no used database";
            try{if (!server.findUsed().createTable(fileName)) return "[ERROR] table already exists";}
            catch (Exception e){
                return "[ERROR] used database not set";
            }
            if (server.getTokens().size() > 4) {
                for (int i = 4; i < server.getTokens().size()-2; i++) {
                    if (i % 2 == 0 && !server.parser.validName(server.getToken(i))) {
                        return "[ERROR] keyword or symbol used";
                    }
                }
                server.findUsed().findTable(fileName).addAttributes(server.getTokens());
            }
        }
        return "[OK]";
    }

    public String insertCommand(DBServer server) throws IOException{
        Integer valueCount = 0;
        String tableName = server.getToken(2).toLowerCase();
        if (server.getUsedDatabase() == null) return "[ERROR] no used database";
        if (!server.parser.parseInsert(server.getTokens())) return "[ERROR] invalid syntax";
        for (int i = 5; i < server.getTokens().size()-2; i++) {
            if (i % 2 != 0){
                ++valueCount;
                if (!server.condParse.validValue(server.getToken(i))) return "[ERROR] invalid value";
            }
        }
        if (!server.findUsed().tableExists(tableName)) return "[ERROR] table doesn't exist";
        if (server.findUsed().findTable(tableName).getAttributes().size() != valueCount+1) return "[ERROR] too few or many values";
        server.findUsed().findTable(tableName).insert(server.getTokens());
        return "[OK]";
    }

    public String dropCommand(DBServer server){
        String fileType = server.getToken(1);
        String fileName = server.getToken(2).toLowerCase();
        if (server.getUsedDatabase() == null) return "[ERROR] no used database";
        if (!server.parser.parseDrop(server.getTokens())) return "[ERROR] invalid syntax";
        if (fileType.equals("database")){
            if (!server.databaseExists(fileName)) return "[ERROR] database doesn't exist";
            if (!server.dropDatabase(fileName)) return "[ERROR] unsuccessful deletion";
        }
        else if (fileType.equals("table")){
            if (!server.findUsed().tableExists(fileName))return "[ERROR] table doesn't exist";
            if (!server.findUsed().dropTable(fileName)) return "[ERROR] unsuccessful deletion";
        }
        return "[OK]";
    }

    public String alterCommand(DBServer server) throws IOException{
        String tableName = server.getToken(2).toLowerCase();
        String actionType = server.getToken(3);
        String attributeName =  server.getToken(4);
        if (server.getUsedDatabase() == null) return "[ERROR] no used database";
        if (!server.parser.parseAlter(server.getTokens())) return "[ERROR] invalid syntax";
        if  (!server.findUsed().tableExists(tableName)) return "[ERROR] table does not exist";
        if (actionType.equals("add")){
            if (!server.parser.validName(attributeName.toLowerCase())) return "[ERROR] keyword or symbol used";
            if (server.findUsed().findTable(tableName).attributes.contains(attributeName.toLowerCase())){
                return "[ERROR] you cannot duplicate attribute names";
            }
        }
        if (actionType.equals("drop")){
            if (attributeName.toLowerCase().equals("id")) return "[ERROR] you cannot drop the ID column";
            if (!server.findUsed().findTable(tableName).attributes.contains(attributeName.toLowerCase())){
                return "[ERROR] attribute doesn't exist";
            }
        }
        server.findUsed().findTable(tableName).alter(server.getTokens());
        return "[OK]";
    }

    public String joinCommand(DBServer server) throws IOException{
        String tableOneName = server.getToken(1).toLowerCase();
        String tableTwoName = server.getToken(3).toLowerCase();
        String tableOneAttribute = server.getToken(5).toLowerCase();
        String tableTwoAttribute = server.getToken(7).toLowerCase();
        if (server.getUsedDatabase() == null) return "[ERROR] no used database";
        if (!server.parser.parseJoin(server.getTokens())) return "[ERROR] invalid syntax";
        if (!server.findUsed().tableExists(tableOneName) || !server.findUsed().tableExists(tableTwoName)){
            return "[ERROR] table does not exist";
        }
        if (tableOneName.equals(tableTwoName)) return "[ERROR] a table cannot be joined on itself";
        if (!server.findUsed().findTable(tableOneName).attributes.contains(tableOneAttribute)
            || !server.findUsed().findTable(tableTwoName).attributes.contains(tableTwoAttribute)){
            return "[ERROR] one or more attribute does not exist";
        }
        return "[OK]\n" + server.findUsed().joinTables(server.getTokens());
    }

    public String selectCommand(DBServer server) throws IOException {
        String name = server.getToken(server.getTokens().indexOf("from")+1);
        int conditionStart = server.getTokens().indexOf("where")+1;
        if (server.getUsedDatabase() == null) return "[ERROR] no used database";
        if (!server.parser.parseSelect(server.getTokens())) return "[ERROR] invalid syntax";
        if (!server.findUsed().tableExists(name)) return "[ERROR] table does not exist";
        server.condHand.addTable(server.findUsed().findTable(name));
        if (!server.getToken(server.getTokens().size()-3).toLowerCase().equals("from")){
            if (!server.condParse.parseCondition(server.getTokens(),conditionStart))return "[ERROR] condition syntax";
            if (!server.condHand.checkExistance(server, name)) return "[ERROR] non-existant condition attribute";
            server.condHand.findMetEntries(server.getTokens(), conditionStart);
        }
        else server.condHand.noCondition();
        if (!server.getToken(1).equals("*")) {
            for (int i = 1; i < server.getTokens().indexOf("from"); i++) {
                if (i % 2 != 0 && !server.findUsed().findTable(name).getAttributes().contains(server.getToken(i))){
                    return "[ERROR] invalid attribute";
                }
            }
            server.condHand.nonAsterisk(server.getTokens(), server.findUsed().findTable(name).getAttributes());
        }
        return "[OK]\n" +  server.condHand.printMetEntries();
    }

    public String deleteCommand(DBServer server) throws IOException {
        String tableName = server.getToken(2).toLowerCase();
        if (server.getUsedDatabase() == null) return "[ERROR] no used database";
        if (!server.parser.parseDelete(server.getTokens())) return "[ERROR] invalid syntax";
        if (!server.condParse.parseCondition(server.getTokens(), 4)) return "[ERROR] condition syntax";
        if (!server.findUsed().tableExists(tableName)) return "[ERROR] table does not exist";
        server.condHand.addTable(server.findUsed().findTable(tableName));
        if(!server.condHand.checkExistance(server, tableName)) return "[ERROR] non-existant condition attribute";
        server.condHand.findMetEntries(server.getTokens(), 4);
        for (int i = 0; i < server.condHand.getMetEntries().size(); i++){
            if (server.findUsed().findTable(tableName).entries.contains(server.condHand.getMetEntries().get(i))){
                server.findUsed().findTable(tableName).deleteEntry(server.condHand.getMetEntries().get(i));
            }
        }
        return "[OK]";
    }

    public String updateCommand(DBServer server) throws IOException {
        String tableName = server.getToken(1).toLowerCase();
        int conditionStart = server.getTokens().indexOf("where")+1;
        if (server.getUsedDatabase() == null) return "[ERROR] no used database";
        if (!server.parser.parseUpdate(server.getTokens())) return "[ERROR] invalid syntax";
        if (!server.condParse.parseCondition(server.getTokens(), conditionStart)) return "[ERROR] condition syntax";
        if (!server.findUsed().tableExists(tableName)) return "[ERROR] table does not exist";
        server.condHand.addTable(server.findUsed().findTable(tableName));
        ArrayList<Integer> attributeIndexes = new ArrayList<Integer>();
        for  (int i = 3; i < server.getTokens().indexOf("where"); i++) {
            if (i % 4 == 3){
                if (server.getToken(i).toLowerCase().equals("id")) return "[ERROR] you cannot edit an ID";
                if (!server.findUsed().findTable(tableName).getAttributes().contains(server.getToken(i))){
                    return "[ERROR] invalid attribute";
                }
                attributeIndexes.add(server.findUsed().findTable(tableName).getAttributes().indexOf(server.getToken(i)));
            }
            if  (i % 4 == 1){
                if (!server.condParse.validValue(server.getToken(i))) return "[ERROR] invalid value";
            }
        }
        if (!server.condHand.checkExistance(server, tableName)) return "[ERROR] non-existant condition attribute";
        server.condHand.findMetEntries(server.getTokens(),conditionStart);
        for (int i = 0; i < server.condHand.getMetEntries().size(); i++){
            if (server.findUsed().findTable(tableName).entries.contains(server.condHand.getMetEntries().get(i))){
                for (int j = 0; j < server.findUsed().findTable(tableName).attributes.size(); j++){
                    //newValue broken down here to preserve short line length
                    String specifiedAttribute = server.findUsed().findTable(tableName).getAttributes().get(j);
                    String newValue = server.getToken(server.getTokens().indexOf(specifiedAttribute)+2);
                    if (attributeIndexes.contains(j)){
                        server.findUsed().findTable(tableName)
                                .updateEntry(server.condHand.getMetEntries().get(i), j, newValue);
                    }
                }
            }
        }
        return "[OK]";
    }
}