package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Comment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommentRepositoryTest {
    private static int CURRENT_USER = 111;
    private CommentDAO commentDAO;
    private CommentRepository commentRepository;
    private Comment comment;
    private  DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @BeforeEach
    void setUp(){
        LocalDate publishDate = LocalDate.parse("2021-05-29",formatter);

        comment = new Comment(1, "je recommande", publishDate, 12345L, CURRENT_USER);
        commentDAO = mock(CommentDAO.class);
        when(commentDAO.findAll()).thenReturn(List.of(comment));
        commentRepository= new CommentRepository(commentDAO);
    }

    @Test
    void testFindByIdSuccess(){
        System.out.println("testFindByIdSuccess");
        when(commentDAO.findById(1)).thenReturn(Optional.of(comment));
        Optional<Comment> result = commentRepository.findById(1);
        assertTrue(result.isPresent());
        assertEquals(comment,result.get());
        verify(commentDAO,times(0)).findById(1);
    }

    @Test
    void testFindByIdDoesNotExist(){
        System.out.println("testFindByIdDoesNotExist");
        when(commentDAO.findById(2)).thenReturn(Optional.empty());
        Optional<Comment> result = commentRepository.findById(2);
        assertFalse(result.isPresent());
        verify(commentDAO,times(1)).findById(2);
    }

    @Test
    void testSaveCommentSuccess(){
        System.out.println("testSaveCommentSuccess");
        LocalDate publishDate = LocalDate.parse("2021-05-29", formatter);
        long isbn = 123456789L;
        Comment comment = new Comment(2, "saveSuccess", publishDate, isbn, CURRENT_USER);
        when(commentDAO.save(comment)).thenReturn(2);
        boolean result = commentRepository.save(comment);
        assertTrue(result);
        verify(commentDAO,times(1)).save(comment);
    }

    @Test
    void testSaveCommentShouldBeUpdated(){
        System.out.println("testSaveCommentShouldBeUpdated");
        LocalDate publishDate = LocalDate.parse("2021-05-29", formatter);
        long isbn = 123456789L;
        Comment comment = new Comment(1, "saveSuccessUpdated", publishDate, isbn, CURRENT_USER);
        when(commentDAO.save(comment)).thenReturn(1);
        boolean result = commentRepository.save(comment);
        assertTrue(result);
        verify(commentDAO,times(1)).save(comment);
    }


    @Test
    void testSaveCommentFailed(){
        System.out.println("testSaveCommentFailed");
        LocalDate publishDate = LocalDate.parse("2021-05-29", formatter);
        long isbn = 123456789L;
        //Unknown user
        Comment comment = new Comment(2, "saveSuccess", publishDate, isbn, 456);
        when(commentDAO.save(comment)).thenReturn(-1);
        boolean result = commentRepository.save(comment);
        assertFalse(result);
        verify(commentDAO,times(1)).save(comment);
    }

    @Test
    void testFindAll(){
        System.out.println("testFindAll");
        when(commentDAO.findAll()).thenReturn(List.of(comment));
        List<Comment> allComments = commentRepository.findAll();
        assertEquals(1,allComments.size());
        verify(commentDAO,times(1)).findAll();
    }

    @Test
    void testDeleteCommentSuccess(){
        System.out.println("testDeleteCommentSuccess");
        when(commentDAO.delete(comment.getId())).thenReturn(true);
        boolean result = commentRepository.delete(comment.getId());
        assertTrue(result);
        verify(commentDAO,times(1)).delete(comment.getId());
    }

    @Test
    void testFindAllByISBN(){
        System.out.println("testFindAllByISBN");
        when(commentDAO.findAllCommentsOfISBN(comment.getBook_isbn())).thenReturn(List.of(comment));
        List<Comment> allBooks = commentRepository.findAllbyISBN(comment.getBook_isbn());
        assertEquals(1,allBooks.size());
        verify(commentDAO,times(1)).findAllCommentsOfISBN(comment.getBook_isbn());
    }

}