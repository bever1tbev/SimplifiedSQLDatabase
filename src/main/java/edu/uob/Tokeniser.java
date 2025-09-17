package edu.uob;

import java.util.ArrayList;
import java.util.Arrays;

public class Tokeniser {
    String[] specialCharacters = {"(", ")", ",", ";"};
    ArrayList<String> tokeniserTokens;
    String[] keywords = {"use", "create", "database", "table", "drop"
            , "alter", "insert", "into", "values", "select", "from"
            , "where", "update", "set", "delete", "join", "and"
            , "on", "add", "or", "like"};

    public Tokeniser(String command){
        String[] fragments = command.split("'");
        tokeniserTokens = new ArrayList<String>();
        for (int i=0; i<fragments.length; i++) {
            // Every other fragment is a string literal, so just add it straight to "result" token list
            if (i%2 != 0) tokeniserTokens.add("'" + fragments[i] + "'");
                // If it's not a string literal, it must be query text (which needs further processing)
            else {
                // Tokenise the fragment into an array of strings - this is the "clever" bit !
                String[] nextBatchOfTokens = tokenise(fragments[i]);
                // Then copy all the tokens into the "result" list (needs a bit of conversion)
                tokeniserTokens.addAll(Arrays.asList(nextBatchOfTokens));
            }
        }
        for (int i=0; i<tokeniserTokens.size(); i++) {
            for (String keyword : keywords) {
                if (tokeniserTokens.get(i).toLowerCase().equals(keyword)) {
                    tokeniserTokens.set(i, keyword);
                }
            }
        }
    }

    public String[] tokenise(String input)
    {
        // Add in some extra padding spaces either side of the "special characters"...
        // so we can be SURE that they are separated by AT LEAST one space (possibly more)
        for (String specialCharacter : specialCharacters) {
            input = input.replace(specialCharacter, " " + specialCharacter + " ");
        }
        // Remove any double spaces (the previous padding activity might have introduced some of these)
        while (input.contains("  ")) input = input.replace("  ", " "); // Replace two spaces by one
        // Remove any whitespace from the beginning and the end that might have been introduced
        input = input.trim();
        // Finally split on the space char (since there will now ALWAYS be a SINGLE space between tokens)
        return input.split(" ");
    }

    public ArrayList<String> getTokens(){
        return tokeniserTokens;
    }

    //marginally saves line space improving readability
    public String getToken(int index){
        return tokeniserTokens.get(index);
    }
}
