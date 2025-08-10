package com.gradlemedium201.businesslogic.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionManagerTest {

    @Mock
    private PlatformTransactionManager platformTransactionManager;

    @Mock
    private TransactionStatus transactionStatus;

    private TransactionManager transactionManager;

    @SuppressWarnings("unchecked")
    @BeforeEach
    public void setUp() {
        transactionManager = new TransactionManager(platformTransactionManager);
        when(platformTransactionManager.getTransaction(any(DefaultTransactionDefinition.class)))
                .thenReturn(transactionStatus);
        when(transactionStatus.isCompleted()).thenReturn(false);
    }

    @Test
    public void testExecuteInTransaction_Success() throws Exception {
        String expected = "Transaction succeeded";
        
        String result = transactionManager.executeInTransaction(() -> expected);
        
        assertEquals(expected, result);
        verify(platformTransactionManager).commit(transactionStatus);
        verify(platformTransactionManager, never()).rollback(any());
    }

    @Test
    public void testExecuteInTransaction_Exception() {
        RuntimeException expectedException = new RuntimeException("Test exception");
        
        assertThrows(RuntimeException.class, () -> 
            transactionManager.executeInTransaction(() -> {
                throw expectedException;
            })
        );
        
        verify(platformTransactionManager, never()).commit(any());
        verify(platformTransactionManager).rollback(transactionStatus);
    }

    @Test
    public void testExecuteWithRetry_SucceedsOnFirstAttempt() throws Exception {
        String expected = "Success";
        
        String result = transactionManager.executeWithRetry(() -> expected, 3);
        
        assertEquals(expected, result);
        verify(platformTransactionManager, times(1)).getTransaction(any());
        verify(platformTransactionManager).commit(transactionStatus);
        verify(platformTransactionManager, never()).rollback(any());
    }

    @Test
    public void testExecuteWithRetry_SucceedsAfterRetries() throws Exception {
        String expected = "Success after retries";
        
        // Mock an action that fails twice but succeeds on the third attempt
        @SuppressWarnings("unchecked")
        TransactionAction<String> retryingAction = mock(TransactionAction.class);
        when(retryingAction.execute())
                .thenThrow(new RuntimeException("First failure"))
                .thenThrow(new RuntimeException("Second failure"))
                .thenReturn(expected);
        
        String result = transactionManager.executeWithRetry(retryingAction, 3);
        
        assertEquals(expected, result);
        verify(retryingAction, times(3)).execute();
        verify(platformTransactionManager, times(3)).getTransaction(any());
        verify(platformTransactionManager).commit(transactionStatus);
        verify(platformTransactionManager, times(2)).rollback(any());
    }

    @Test
    public void testExecuteWithRetry_FailsAfterAllRetries() throws Exception {
        RuntimeException expectedException = new RuntimeException("Test exception");
        
        // Mock an action that always fails
        @SuppressWarnings("unchecked")
        TransactionAction<String> failingAction = mock(TransactionAction.class);
        when(failingAction.execute()).thenThrow(expectedException);
        
        RuntimeException thrownException = assertThrows(RuntimeException.class, () -> 
            transactionManager.executeWithRetry(failingAction, 2)
        );
        
        assertEquals(expectedException, thrownException);
        verify(failingAction, times(3)).execute(); // Initial attempt + 2 retries
        verify(platformTransactionManager, times(3)).getTransaction(any());
        verify(platformTransactionManager, never()).commit(any());
        verify(platformTransactionManager, times(3)).rollback(any());
    }
}