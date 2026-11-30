package com.example.application_service.dao;

import com.example.application_service.entity.Photo;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class PhotoDao extends BaseHibernateDao<Photo, Integer> {

    private static final String FIND_BY_ID_QUERY = "from Photo where id=:photoId";
    private static final String PARAMETER_PHOTO_ID = "photoId";

    public PhotoDao(SessionFactory sessionFactory) {
        super(sessionFactory, Photo.class);
    }

    public void addPhoto(Photo photo) {
        save(photo);
    }

    public Photo getPhotoById(int photoId) {
        return currentSession()
                .createQuery(FIND_BY_ID_QUERY, Photo.class)
                .setParameter(PARAMETER_PHOTO_ID, photoId)
                .getSingleResult();
    }
}
