package com.mycompany.quickchatapp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.Random;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class Messages {

    private String sender;
    private String messageID;
    private String recipient;
    private String userMessage;
    private int messageNumber;
    private String messageHash;

    private static ArrayList<Messages> sentMessages = new ArrayList<>();
    private static ArrayList<Messages> storedMessages = new ArrayList<>();
    private static ArrayList<Messages> disregardedMessages = new ArrayList<>();

    private static ArrayList<String> messageIDs = new ArrayList<>();
    private static ArrayList<String> messageHashes = new ArrayList<>();

    private static int totalMessages = 0;

    public Messages(String sender, String recipient, String userMessage, int messageNumber) {
        this.sender = sender;
        this.messageID = generateMessageID();
        this.recipient = recipient;
        this.userMessage = userMessage;
        this.messageNumber = messageNumber;
        this.messageHash = createMessageHash();

        messageIDs.add(this.messageID);
        messageHashes.add(this.messageHash);
    }

    // Generate random 10 digit ID
    private String generateMessageID() {
        Random random = new Random();
        StringBuilder id = new StringBuilder();

        for (int i = 0; i < 10; i++) {
            id.append(random.nextInt(10));
        }

        return id.toString();
    }

    // Getters
    public String getSender() {
        return sender;
    }

    public String getMessageID() {
        return messageID;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getUserMessage() {
        return userMessage;
    }

    public String getMessageHash() {
        return messageHash;
    }

    // Check Message ID
    public boolean checkMessageID() {
        return messageID.length() == 10;
    }

    // Check recipient cell number
    public String checkRecipientCell() {
        if (recipient.matches("^\\+27\\d{9}$")) {
            return "Cell phone number successfully captured.";
        } else {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
    }

    // Check message length
    public String checkMessageLength() {
        if (userMessage.length() <= 250) {
            return "Message ready to send.";
        } else {
            int excess = userMessage.length() - 250;
            return "Message exceeds 250 characters by " + excess + "; please reduce the size.";
        }
    }

    // Create message hash
    public String createMessageHash() {
        String firstTwo = messageID.substring(0, 2);
        String[] words = userMessage.trim().split("\\s+");
        String firstWord = words[0].replaceAll("[^a-zA-Z0-9]", "");
        String lastWord = words[words.length - 1].replaceAll("[^a-zA-Z0-9]", "");

        return (firstTwo + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    // Send / Disregard / Store
    public String sentMessage(int option) {
        switch (option) {
            case 1:
                sentMessages.add(this);
                totalMessages++;
                return "Message successfully sent.";

            case 2:
                disregardedMessages.add(this);
                return "Press 0 to delete the message.";

            case 3:
                storedMessages.add(this);
                saveMessagesToJson();
                return "Message successfully stored.";

            case 4:
                Messages.storedMessageMenu();
                return "Stored Messages Menu Opened";

            default:
                return "Invalid option.";
        }
    }

    // Display sent messages
    public static void displaySentMessages() {
        if (sentMessages.isEmpty()) {
            System.out.println("No sent messages.");
            return;
        }

        for (Messages msg : sentMessages) {
            System.out.println("-------------------------");
            System.out.println("Message ID: " + msg.getMessageID());
            System.out.println("Message Hash: " + msg.getMessageHash());
            System.out.println("Recipient: " + msg.getRecipient());
            System.out.println("Message: " + msg.getUserMessage());
        }
    }

    // Print sent messages
    public static String printMessage() {
        String output = "";

        for (Messages msg : sentMessages) {
            output += "Message ID: " + msg.getMessageID() + "\n";
            output += "Message Hash: " + msg.getMessageHash() + "\n";
            output += "Recipient: " + msg.getRecipient() + "\n";
            output += "Message: " + msg.getUserMessage() + "\n\n";
        }

        return output;
    }

    // Display sender and recipient of stored messages
    public static void displaySendersRecipients() {
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages.");
            return;
        }

        for (Messages msg : storedMessages) {
            System.out.println("Sender: " + msg.getSender() + " | Recipient: " + msg.getRecipient());
        }
    }

    // Display longest stored message
    public static void displayLongestMessage() {
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages.");
            return;
        }

        Messages longest = storedMessages.get(0);

        for (Messages msg : storedMessages) {
            if (msg.getUserMessage().length() > longest.getUserMessage().length()) {
                longest = msg;
            }
        }

        System.out.println(longest.getUserMessage());
    }

    // Search by message ID
    public static void searchByID() {
        Scanner input = new Scanner(System.in);

        System.out.print("Enter Message ID: ");
        String id = input.nextLine();

        for (Messages msg : storedMessages) {
            if (msg.getMessageID().equals(id)) {
                System.out.println("Recipient: " + msg.getRecipient());
                System.out.println("Message: " + msg.getUserMessage());
                return;
            }
        }

        System.out.println("Message not found.");
    }

    // Search by recipient
    public static void searchByRecipient() {
        Scanner input = new Scanner(System.in);

        System.out.print("Enter Recipient: ");
        String recipient = input.nextLine();

        boolean found = false;

        for (Messages msg : storedMessages) {
            if (msg.getRecipient().equalsIgnoreCase(recipient)) {
                System.out.println(msg.getUserMessage());
                found = true;
            }
        }

        if (!found) {
            System.out.println("No messages found for this recipient.");
        }
    }

    // Delete by hash
    public static void deleteByHash() {
        Scanner input = new Scanner(System.in);

        System.out.print("Enter Hash: ");
        String hash = input.nextLine();

        for (int i = 0; i < storedMessages.size(); i++) {
            if (storedMessages.get(i).getMessageHash().equals(hash)) {
                String deletedText = storedMessages.get(i).getUserMessage();
                storedMessages.remove(i);
                saveMessagesToJson();
                System.out.println("Message: \"" + deletedText + "\" successfully deleted.");
                return;
            }
        }

        System.out.println("Hash not found.");
    }

    // Generate report
    public static void generateReport() {
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages.");
            return;
        }

        System.out.println("\nMESSAGE REPORT");

        for (Messages msg : storedMessages) {
            System.out.println("------------------");
            System.out.println("Message ID: " + msg.getMessageID());
            System.out.println("Message Hash: " + msg.getMessageHash());
            System.out.println("Recipient: " + msg.getRecipient());
            System.out.println("Message: " + msg.getUserMessage());
        }
    }

    // Return total sent messages
    public static int returnTotalMessages() {
        return totalMessages;
    }

    // Store messages in JSON
    public static void saveMessagesToJson() {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();

        try (FileWriter writer = new FileWriter("messages.json")) {
            gson.toJson(storedMessages, writer);
        } catch (IOException e) {
            System.out.println("Error saving messages.");
        }
    }

    // Load messages from JSON
    public static void loadMessagesFromJson() {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader("messages.json")) {
            Type listType = new TypeToken<ArrayList<Messages>>() {}.getType();
            storedMessages = gson.fromJson(reader, listType);

            if (storedMessages == null) {
                storedMessages = new ArrayList<>();
            }

            System.out.println("Messages loaded successfully.");
        } catch (IOException e) {
            System.out.println("No JSON file found.");
        }
    }

    // Stored message menu
    public static void storedMessageMenu() {
        Scanner input = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\nSTORED MESSAGES");
            System.out.println("1. Display Sender and Recipient");
            System.out.println("2. Longest Stored Message");
            System.out.println("3. Search by Message ID");
            System.out.println("4. Search by Recipient");
            System.out.println("5. Delete by Hash");
            System.out.println("6. Generate Report");
            System.out.println("7. Load JSON Messages");
            System.out.println("0. Back");

            choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1:
                    displaySendersRecipients();
                    break;

                case 2:
                    displayLongestMessage();
                    break;

                case 3:
                    searchByID();
                    break;

                case 4:
                    searchByRecipient();
                    break;

                case 5:
                    deleteByHash();
                    break;

                case 6:
                    generateReport();
                    break;

                case 7:
                    loadMessagesFromJson();
                    displaySendersRecipients();
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        } while (choice != 0);
    }

    public static void resetData() {
    sentMessages.clear();
    storedMessages.clear();
    disregardedMessages.clear();
    messageIDs.clear();
    messageHashes.clear();
    totalMessages = 0;
}
    
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.println("Welcome to QuickChat.");

        System.out.println("How many messages would you like to enter?");
        int messagesToEnter = input.nextInt();
        input.nextLine();

        while (true) {
            System.out.println("\n1. Send Messages");
            System.out.println("2. Show recently sent messages");
            System.out.println("3. Stored Messages");
            System.out.println("4. Quit");

            System.out.print("Choose option: ");
            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1:
                    for (int i = 0; i < messagesToEnter; i++) {
                        System.out.println("\nMessage " + (i + 1));

                        System.out.print("Enter username: ");
                        String username = input.nextLine();

                        System.out.print("Enter recipient: ");
                        String recipient = input.nextLine();

                        System.out.print("Enter message: ");
                        String text = input.nextLine();

                        Messages msg = new Messages(username, recipient, text, i + 1);

                        String recipientCheck = msg.checkRecipientCell();
                        System.out.println(recipientCheck);
                        if (!recipientCheck.equals("Cell phone number successfully captured.")) {
                            continue;
                        }

                        String messageCheck = msg.checkMessageLength();
                        System.out.println(messageCheck);
                        if (!messageCheck.equals("Message ready to send.")) {
                            continue;
                        }

                        if (!msg.checkMessageID()) {
                            System.out.println("Message ID is invalid.");
                            continue;
                        }

                        System.out.println("Message ID generated: " + msg.getMessageID());
                        System.out.println("Message Hash: " + msg.getMessageHash());

                        System.out.println("\n1. Send Message");
                        System.out.println("2. Disregard Message");
                        System.out.println("3. Store Message");

                        int option = input.nextInt();
                        input.nextLine();

                        System.out.println(msg.sentMessage(option));

                        if (option == 1) {
                            System.out.println("\nFULL MESSAGE DETAILS");
                            System.out.println("Message ID: " + msg.getMessageID());
                            System.out.println("Message Hash: " + msg.getMessageHash());
                            System.out.println("Recipient: " + msg.getRecipient());
                            System.out.println("Message: " + msg.getUserMessage());
                        }
                    }
                    break;

                case 2:
                    System.out.println("\nRECENTLY SENT MESSAGES");
                    if (Messages.returnTotalMessages() == 0) {
                        System.out.println("No messages have been sent.");
                    } else {
                        Messages.displaySentMessages();
                    }
                    break;

                case 3:
                    System.out.println("\nOpening Stored Messages Menu");
                    Messages.storedMessageMenu();
                    break;

                case 4:
                    System.out.println("\nTotal messages sent: " + Messages.returnTotalMessages());
                    System.out.println("Goodbye!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}