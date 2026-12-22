create table book_author (
    book_id bigint references books,
    author_id bigint references authors,
    primary key(book_id,
    author_id)
);
