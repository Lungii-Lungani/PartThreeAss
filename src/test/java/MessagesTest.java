package com.mycompany.quickchatapp;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MessagesTest {

    @BeforeEach
    public void setUp() {
        Messages.resetData();
    }

    @Test
    public void testCheckMessageID() {
        Messages msg = new Messages("Developer", "+27834557896", "Did you get the cake?", 1);
        assertTrue(msg.checkMessageID());
    }

    @Test
    public void testCheckRecipientCellSuccess() {
        Messages msg = new Messages("Developer", "+27834557896", "Did you get the cake?", 1);
        assertEquals("Cell phone number successfully captured.", msg.checkRecipientCell());
    }

    @Test
    public void testCheckRecipientCellFailure() {
        Messages msg = new Messages("Developer", "0834557896", "Did you get the cake?", 1);
        assertEquals(
            "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.",
            msg.checkRecipientCell()
        );
    }

    @Test
    public void testCheckMessageLengthSuccess() {
        Messages msg = new Messages("Developer", "+27834557896", "Did you get the cake?", 1);
        assertEquals("Message ready to send.", msg.checkMessageLength());
    }

    @Test
    public void testCheckMessageLengthFailure() {
        String longText = "a".repeat(260);
        Messages msg = new Messages("Developer", "+27834557896", longText, 1);
        assertEquals("Message exceeds 250 characters by 10; please reduce the size.", msg.checkMessageLength());
    }

    @Test
    public void testCreateMessageHash() {
        Messages msg = new Messages("Developer", "+27718693002", "Hi Mike, can you join us for dinner tonight?", 0);
        assertTrue(msg.getMessageHash().matches("\\d{2}:0:HITONIGHT"));
    }

    @Test
    public void testSentMessageOption1() {
        Messages msg = new Messages("Developer", "+27718693002", "Did you get the cake?", 1);
        assertEquals("Message successfully sent.", msg.sentMessage(1));
    }

    @Test
    public void testSentMessageOption2() {
        Messages msg = new Messages("Developer", "+27718693002", "Did you get the cake?", 1);
        assertEquals("Press 0 to delete the message.", msg.sentMessage(2));
    }

    @Test
    public void testSentMessageOption3() {
        Messages msg = new Messages("Developer", "+27718693002", "Did you get the cake?", 1);
        assertEquals("Message successfully stored.", msg.sentMessage(3));
    }

    @Test
    public void testReturnTotalMessages() {
        Messages msg = new Messages("Developer", "+27718693002", "Did you get the cake?", 1);
        msg.sentMessage(1);
        assertEquals(1, Messages.returnTotalMessages());
    }

    @Test
    public void testStoredMessageAdded() {
        Messages msg = new Messages("Developer", "+27838884567", "Where are you? You are late! I have asked you to be on time.", 2);
        String result = msg.sentMessage(3);
        assertEquals("Message successfully stored.", result);
    }

    @Test
    public void testSentMessageAdded() {
        Messages msg = new Messages("Developer", "+27834557896", "Did you get the cake?", 1);
        String result = msg.sentMessage(1);
        assertEquals("Message successfully sent.", result);
    }

    @Test
    public void testDisregardedMessageAdded() {
        Messages msg = new Messages("Developer", "+27834484567", "Yohoooo, I am at your gate.", 3);
        String result = msg.sentMessage(2);
        assertEquals("Press 0 to delete the message.", result);
    }

    @Test
    public void testTotalMessagesSent() {
        Messages msg1 = new Messages("Developer", "+27834557896", "Did you get the cake?", 1);
        Messages msg2 = new Messages("Developer", "+27838884567", "It is dinner time !", 4);
        msg1.sentMessage(1);
        msg2.sentMessage(1);
        assertEquals(2, Messages.returnTotalMessages());
    }
}
