package edu.uob;

import java.util.ArrayList;
import java.util.Scanner;

//Was originally going to be called Condition, but that's a preexisting class within Java
public class SQLCondition {
    String comparator;
    String value;
    String attribute;
    ArrayList<ArrayList<String>> metEntries;

    public SQLCondition(){
        metEntries = new ArrayList<ArrayList<String>>();
    }

    public void addContents(String inputAttribute, String inputComparator, String inputValue){
        attribute = inputAttribute;
        comparator = inputComparator;
        value = inputValue;
    }

    public void findMetEntries(ArrayList<ArrayList<String>> table) {
        int index = table.get(0).indexOf(attribute);
        for (int i = 1; i < table.size(); i++){
            String tableEntry = table.get(i).get(index);
            switch (comparator) {
                case "==":
                    try{
                        if (Integer.parseInt(tableEntry) == Integer.parseInt(value)){
                            metEntries.add(table.get(i));
                        }
                    }catch(Exception e){
                        try {
                            if (Float.parseFloat(tableEntry) == Float.parseFloat(value)){
                                metEntries.add(table.get(i));
                            }
                        }catch(Exception ex){
                            if ((value.toLowerCase().equals("false") && tableEntry.toLowerCase().equals("false"))
                                    || (value.toLowerCase().equals("true") && tableEntry.toLowerCase().equals("true"))){
                                metEntries.add(table.get(i));
                            }
                            else if (ConditionParser.isSingleQuoted(value)){
                                if (tableEntry.toLowerCase().equals(value.toLowerCase().split("\'")[1])){
                                    metEntries.add(table.get(i));
                                }
                            }
                        }
                    }
                    break;
                case "!=":
                    try{
                        if (Integer.parseInt(tableEntry) != Integer.parseInt(value)){
                            metEntries.add(table.get(i));
                        }
                    }catch(Exception e){
                        try {
                            if (Float.parseFloat(tableEntry) != Float.parseFloat(value)){
                                metEntries.add(table.get(i));
                            }
                        }catch(Exception ex){
                            if ((value.toLowerCase().equals("true") && tableEntry.toLowerCase().equals("false"))
                                    || (value.toLowerCase().equals("false") && tableEntry.toLowerCase().equals("true"))){
                                metEntries.add(table.get(i));
                            }
                            else if (ConditionParser.isSingleQuoted(value)){
                                if (!tableEntry.toLowerCase().equals(value.toLowerCase().split("\'")[1])){
                                    metEntries.add(table.get(i));
                                }
                            }
                        }
                    }
                    break;
                case ">":
                    try{
                        if (Integer.parseInt(tableEntry) > Integer.parseInt(value)){
                            metEntries.add(table.get(i));
                        }
                    }catch(Exception e){
                        try {
                            if (Float.parseFloat(tableEntry) > Float.parseFloat(value)){
                                metEntries.add(table.get(i));
                            }
                        }catch(Exception ex){break;}
                    }
                    break;
                case "<":
                    try{
                        if (Integer.parseInt(tableEntry) < Integer.parseInt(value)){
                            metEntries.add(table.get(i));
                        }
                    }catch(Exception e){
                        try {
                            if (Float.parseFloat(tableEntry) < Float.parseFloat(value)){
                                metEntries.add(table.get(i));
                            }
                        }catch(Exception ex){break;}
                    }
                    break;
                case ">=":
                    try{
                        if (Integer.parseInt(tableEntry) >= Integer.parseInt(value)){
                            metEntries.add(table.get(i));
                        }
                    }catch(Exception e){
                        try {
                            if (Float.parseFloat(tableEntry) >= Float.parseFloat(value)){
                                metEntries.add(table.get(i));
                            }
                        }catch(Exception ex){break;}
                    }
                    break;
                case "<=":
                    try{
                        if (Integer.parseInt(tableEntry) <= Integer.parseInt(value)){
                            metEntries.add(table.get(i));
                        }
                    }catch(Exception e){
                        try {
                            if (Float.parseFloat(tableEntry) <= Float.parseFloat(value)){
                                metEntries.add(table.get(i));
                            }
                        }catch(Exception ex){break;}
                    }
                    break;
                case "like":
                    if (tableEntry.toLowerCase().contains(value.toLowerCase().split("\'")[1])){
                        metEntries.add(table.get(i));
                    }
                    break;
            }
        }
    }

    public ArrayList<ArrayList<String>> getMetEntries(){
        return metEntries;
    }

    public void setMetEntries(ArrayList<ArrayList<String>> table){
        metEntries = table;
    }
}
