package com.example.application_service.dao;

import com.example.application_service.entity.Photo;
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
class PhotoDaoTest {

    private static final int PHOTO_ID = 1;
    private static final String SELECT_ALL_QUERY = "from Photo";

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private Session session;

    @Mock
    private Query<Photo> query;

    private PhotoDao photoDao;

    @BeforeEach
    void setUp() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        photoDao = new PhotoDao(sessionFactory);
    }

    @Test
    void saveShouldPersistPhoto() {
        Photo photo = new Photo();

        photoDao.save(photo);

        verify(session).persist(photo);
    }

    @Test
    void updateShouldMergePhoto() {
        Photo photo = new Photo();

        photoDao.update(photo);

        verify(session).merge(photo);
    }

    @Nested
    class FindByIdTests {

        @Test
        void shouldReturnPhotoWhenPresent() {
            Photo photo = new Photo();
            when(session.find(Photo.class, PHOTO_ID)).thenReturn(photo);

            Optional<Photo> actualPhoto = photoDao.findById(PHOTO_ID);

            assertEquals(Optional.of(photo), actualPhoto);
        }

        @Test
        void shouldReturnEmptyWhenAbsent() {
            when(session.find(Photo.class, PHOTO_ID)).thenReturn(null);

            Optional<Photo> actualPhoto = photoDao.findById(PHOTO_ID);

            assertTrue(actualPhoto.isEmpty());
        }
    }

    @Nested
    class FindAllTests {

        @Test
        void shouldReturnPhotosWhenExist() {
            Photo photo = new Photo();
            when(session.createQuery(SELECT_ALL_QUERY, Photo.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of(photo));

            List<Photo> actualPhotos = photoDao.findAll();

            assertEquals(List.of(photo), actualPhotos);
        }

        @Test
        void shouldReturnEmptyListWhenNoneExist() {
            when(session.createQuery(SELECT_ALL_QUERY, Photo.class)).thenReturn(query);
            when(query.getResultList()).thenReturn(List.of());

            List<Photo> actualPhotos = photoDao.findAll();

            assertTrue(actualPhotos.isEmpty());
        }
    }

    @Nested
    class DeleteByIdTests {

        @Test
        void shouldRemovePhotoWhenPresent() {
            Photo photo = new Photo();
            when(session.find(Photo.class, PHOTO_ID)).thenReturn(photo);

            photoDao.deleteById(PHOTO_ID);

            verify(session).remove(photo);
        }

        @Test
        void shouldNotRemoveWhenAbsent() {
            when(session.find(Photo.class, PHOTO_ID)).thenReturn(null);

            photoDao.deleteById(PHOTO_ID);

            verify(session, never()).remove(any());
        }
    }
}
