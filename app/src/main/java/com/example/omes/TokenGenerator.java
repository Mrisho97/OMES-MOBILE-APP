package com.example.omes;

import java.security.SecureRandom;

public class TokenGenerator {
    public static String generateToken(String meternumber){
        String token;
            token=generateRandomToken();
        return token;
    }

    private static String generateRandomToken(){
        SecureRandom randomNumbers= new SecureRandom();
        StringBuilder tokenBuilder=new StringBuilder();
        int firstDigit=1+randomNumbers.nextInt(9); //fist digit from 1 to 9
        tokenBuilder.append(firstDigit);

        for(int i=0; i<19;i++){
            int digit=randomNumbers.nextInt(10);
            tokenBuilder.append(digit);//Random digit between 0 and 9
        }
        return tokenBuilder.toString();
    }
}
