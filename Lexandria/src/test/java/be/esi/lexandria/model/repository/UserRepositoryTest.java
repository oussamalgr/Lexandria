package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Comment;
import be.esi.lexandria.model.dto.UserDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

class UserRepositoryTest {

    private UserDao userDAO;
    private UserRepository userRepository;
    private UserDTO user;

    @BeforeEach
    void setUp(){
        user = new UserDTO("Oussama", "hash","salt");
        userDAO = mock(UserDao.class);

        when(userDAO.findAll()).thenReturn(List.of(user));
        userRepository= new UserRepository(userDAO);
    }

    @Test
    void testFindIDByPseudoSuccess(){
        System.out.println("testFindIDByPseudo");
        List<UserDTO> oussamaUser = userDAO.findAll();
        //1 because it's a generated ID and it  always starts with 1.
        when(userDAO.findIDByPseudo(user.getPseudo())).thenReturn(1);
        //return 0 if not found, otherwise the generated ID
        int result = userRepository.findIDByPseudo(user.getPseudo());
        assertNotEquals(0,result);
        verify(userDAO,times(1)).findIDByPseudo(user.getPseudo());
    }

    @Test
    void testFindIDByPseudoFailed(){
        System.out.println("testFindIdByPseudo");
        String username = "Unknown";
        when(userDAO.findIDByPseudo(username)).thenReturn(0);
        int result = userRepository.findIDByPseudo(username);
        assertEquals(0,result);
        verify(userDAO,times(1)).findIDByPseudo(username);

    }

    @Test
    void testFindAll(){
        System.out.println("testFindAll");
        when(userDAO.findAll()).thenReturn(List.of(user));
        List<UserDTO> userDTOList = userRepository.findAll();
        assertEquals(1,userDTOList.size());
        verify(userDAO,times(1)).findAll();
    }

    @Test
    void testDeleteSuccess(){
        System.out.println("testDeleteSuccess");
        when(userDAO.delete(user.getPseudo())).thenReturn(true);
        boolean result = userRepository.delete(user.getPseudo());
        assertTrue(result);
        verify(userDAO,times(1)).delete(user.getPseudo());
    }
    @Test
    void testDeleteFailed(){
        System.out.println("testDeleteSuccess");
        String username = "Unknown";
        when(userDAO.delete(username)).thenReturn(false);
        boolean result = userRepository.delete(username);
        assertFalse(result);
        verify(userDAO,times(1)).delete(username);
    }
    @Test
    void testSaveSuccess(){
        System.out.println("testSaveSuccess");
        UserDTO userDTO = new UserDTO("jashan","hashed_","salted_");
        when(userDAO.save(userDTO)).thenReturn(true);
        boolean result = userRepository.save(userDTO);
        assertTrue(result);
        verify(userDAO,times(1)).save(userDTO);
    }
    @Test
    void testSaveFailed(){
        System.out.println("testSaveFailed");
        UserDTO userDTO = new UserDTO("Oussama","hashed_","salted_");
        when(userDAO.save(userDTO)).thenReturn(false);
        boolean result = userRepository.save(userDTO);
        // Because of UNIQUE Constraint
        assertFalse(result);
        verify(userDAO,times(1)).save(userDTO);
    }



}