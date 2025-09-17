package edu.uob;

import java.io.*;
import java.util.*;

public class Database {
    File location;
    String name;
    String parent;
    ArrayList<Table> tables;
    FileReader reader;
    BufferedReader buffReader;

    public Database(String databaseName, File databaseLocation, String parentFolder) {
        name = databaseName;
        location = databaseLocation;
        parent = parentFolder;
        tables = new ArrayList<Table>();
    }

    public Table findTable(String tableName) throws IOException {
        for (Table table : tables){
            if (table.name.equals(tableName)) return table;
        }
        ArrayList<String> tempArray = new ArrayList<String>();
        File tempFile = new File(parent + File.separator + name + File.separator + tableName + ".tab");
        Table tempTable = new Table(tableName, tempFile, name);
        reader = new FileReader(tempFile);
        buffReader = new BufferedReader(reader);
        String[] lineHold = buffReader.readLine().split("\t");
        buffReader.close();
        for (int i = 0; i < lineHold.length; i++) {
            tempArray.add(lineHold[i]);
        }
        tempTable.setAttributes(tempArray);
        tables.add(tempTable);
        return tempTable;
    }

    public boolean createTable(String tableName) throws IOException{
        File tableLocation = new File(parent + File.separator + name + File.separator + tableName + ".tab");
        if (tableLocation.createNewFile()){
            tables.add(new Table(tableName, tableLocation, name));
            return true;
        }
        else return false;
    }

    public boolean dropTable(String tableName){
        for (Table table : tables){
            if (table.name.equals(tableName)){
                if (table.file.delete()){
                    tables.remove(table);
                    return true;
                }
            }
        }
        return false;
    }

    public String joinTables(ArrayList<String> tokens) throws IOException {
        ArrayList<ArrayList<String>> table1 = findTable(tokens.get(1).toLowerCase()).fileToArray();
        ArrayList<ArrayList<String>> table2 = findTable(tokens.get(3).toLowerCase()).fileToArray();
        ArrayList<ArrayList<String>> joinedTables = new ArrayList<ArrayList<String>>();
        ArrayList<String> tempRow = new ArrayList<String>();
        String output = "";
        Integer attributeIndex1 = table1.get(0).indexOf(tokens.get(5).toLowerCase());
        Integer attributeIndex2 = table2.get(0).indexOf(tokens.get(7).toLowerCase());
        Integer currentId = 1;
        tempRow.add("id");
        for (int i = 0; i < table1.get(0).size(); i++) {
            if (!table1.get(0).get(i).equals(tokens.get(5).toLowerCase()) && !table1.get(0).get(i).equals("id")) {
                tempRow.add(tokens.get(1).toLowerCase() + "." + table1.get(0).get(i));
            }
        }
        for (int i = 0; i < table2.get(0).size(); i++) {
            if (!table2.get(0).get(i).equals(tokens.get(7).toLowerCase()) && !table2.get(0).get(i).equals("id")) {
                tempRow.add(tokens.get(3).toLowerCase() + "." + table2.get(0).get(i));
            }
        }
        joinedTables.add(tempRow);
        for (int i = 1; i < table1.size(); i++) {
            for (int j = 1; j < table2.size(); j++) {
                if (table1.get(i).get(attributeIndex1).equals(table2.get(j).get(attributeIndex2))){
                    tempRow = new ArrayList<String>();
                    tempRow.add(currentId.toString());
                    ++currentId;
                    for (int k = 1; k < table1.get(i).size(); k++) {
                        if (k != attributeIndex1){
                            tempRow.add(table1.get(i).get(k));
                        }
                    }
                    for (int k = 1; k < table2.get(j).size(); k++) {
                        if (k != attributeIndex2){
                            tempRow.add(table2.get(j).get(k));
                        }
                    }
                    joinedTables.add(tempRow);
                }
            }
        }
        for (ArrayList<String> joinedTable : joinedTables) {
            for (String s : joinedTable) {
                output = output.concat(s + "\t");
            }
            output = output.concat("\n");
        }
        return output;
    }

    public boolean tableExists(String tableName){
        return new File(parent + File.separator + name + File.separator + tableName + ".tab").exists();
    }
}
