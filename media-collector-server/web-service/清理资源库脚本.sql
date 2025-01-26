

delete
from movie
where library_id not in (select id from library);
delete
from tv
where library_id not in (select id from library);

delete
from collections
where library_id not in (select id from library);

delete
from movie_actor
where movie_id not in (select id from movie);
delete
from movie_genre
where movie_id not in (select id from movie);

delete
from tv_genre
where tv_id not in (select id from tv);

delete
from movie_tag
where movie_id not in (select id from movie);
delete
from movie_preview
where movie_id not in (select id from movie);
delete
from movie_producer
where movie_id not in (select id from movie);
delete
from movie_studio
where movie_id not in (select id from movie);


delete
from cartoon_tag
where cartoon_id not in (select id from cartoon);

delete
from cartoon_author
where cartoon_id not in (select id from cartoon);



delete
from user_entity
where type = 1
  and entity_id not in (select id from movie);
delete
from user_entity
where type = 2
  and entity_id not in (select id from movie_file);
delete
from user_entity
where type = 3
  and entity_id not in (select id from tv);
delete
from user_entity
where type = 4
  and entity_id not in (select id from tv_season);
delete
from user_entity
where type = 5
  and entity_id not in (select id from tv_episode);
delete
from user_entity
where type = 6
  and entity_id not in (select id from cartoon);
delete
from user_entity
where type = 7
  and entity_id not in (select id from cartoon);
delete
from user_entity
where type = 8
  and entity_id not in (select id from collections);


-- 清理演员头像

delete
FROM resource
WHERE source_type = 2
  AND (
    NOT EXISTS(SELECT * FROM actor WHERE actor.thumb_resource_uuid = resource.uuid)
        AND NOT EXISTS(SELECT * FROM producer WHERE producer.thumb_resource_uuid = resource.uuid));

-- 清理预览图

delete
FROM resource
WHERE source_type = 4
  AND (
    NOT EXISTS(SELECT * FROM movie_preview WHERE movie_preview.uuid = resource.uuid)
        AND NOT EXISTS(SELECT * FROM movie_preview WHERE movie_preview.gif_uuid = resource.uuid));

delete
FROM resource
WHERE source_type = 4
  AND (
    NOT EXISTS(SELECT * FROM movie_preview WHERE movie_preview.uuid = resource.uuid)
        AND NOT EXISTS(SELECT * FROM movie_preview WHERE movie_preview.gif_uuid = resource.uuid));


