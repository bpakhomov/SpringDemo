package com.example.application_service.dao;

import com.example.application_service.entity.File;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FilesDaoTest {

    private static final long FILE_ID = 1L;
    private static final String SELECT_ALL_QUERY = "from File";

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private Session session;

    @Mock
    private Query<File> query;

    private FilesDao filesDao;

    @BeforeEach
    void setUp() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        filesDao = new FilesDao(sessionFactory);
    }

    @Test
    void saveShouldPersistFile() {
        File file = new File();

        filesDao.save(file);

        verify(session).persist(file);
    }

    @Test
    void updateShouldMergeFile() {
        File file = new File();

        filesDao.update(file);

        verify(session).merge(file);
    }

    @Nested
    class FindByIdTests {

        @Test
        void shouldReturnFileWhenPresent() {
            File file = new File();
            when(session.find(File.class, FILE_ID)).thenReturn(file);

            Optional<File> actualFile = filesDao.findById(FILE_ID);

            assertEquals(Optional.of(file), actualFile);
        }

        @Test
        void shouldReturnEmptyWhenAbsent() {
            when(session.find(File.class, FILE_ID)).thenReturn(null);

            Optional<File> actualFile = filesDao.findById(FILE_ID);

            assertTrue(actualFile.isEmpty());
        }
    }

    @Nested
    class FindAllTests {

        @Test
        void shouldReturnFilesWhenExist() {
            File file = new File();
            when(session.createQuery(SELECT_ALL_QUERY, File.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of(file));

            List<File> actualFiles = filesDao.findAll();

            assertEquals(List.of(file), actualFiles);
        }

        @Test
        void shouldReturnEmptyListWhenNoneExist() {
            when(session.createQuery(SELECT_ALL_QUERY, File.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of());

            List<File> actualFiles = filesDao.findAll();

            assertTrue(actualFiles.isEmpty());
        }
    }

    @Nested
    class DeleteByIdTests {

        @Test
        void shouldRemoveFileWhenPresent() {
            File file = new File();
            when(session.find(File.class, FILE_ID)).thenReturn(file);

            filesDao.deleteById(FILE_ID);

            verify(session).remove(file);
        }

        @Test
        void shouldNotRemoveWhenAbsent() {
            when(session.find(File.class, FILE_ID)).thenReturn(null);

            filesDao.deleteById(FILE_ID);

            verify(session, never()).remove(any());
        }
    }
}
