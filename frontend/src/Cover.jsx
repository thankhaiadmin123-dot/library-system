import { useState } from 'react';

export const coverClass = (title) => {
  let h = 0;

  for (const c of title) {
    h = (h * 31 + c.charCodeAt(0)) % 8;
  }

  return `c${h}`;
};

export default function Cover({ book, big = false }) {
  const [broken, setBroken] = useState(false);

  const cls = `cover${big ? ' big' : ''} ${coverClass(book.title)}`;

  if (book.hasCover && !broken) {
    return (
      <div className={`${cls} has-img`} aria-hidden="true">
        <img
          className="cover-book"
          src={`/api/books/${book.id}/cover`}
          alt=""
          loading="lazy"
          onError={() => setBroken(true)}
        />
      </div>
    );
  }

  return (
    <div className={cls} aria-hidden="true">
      <div className="cover-book cover-placeholder">
        <span className="cover-category">
          {book.category}
        </span>

        <span className="cover-title">
          {book.title}
        </span>

        <span className="cover-author">
          {book.author}
        </span>
      </div>
    </div>
  );
}