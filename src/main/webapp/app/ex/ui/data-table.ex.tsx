import React from 'react';

export interface IColumnEx<T> {
  key: string;
  header: string;
  render: (row: T) => React.ReactNode;
  numeric?: boolean;
}

interface IProps<T> {
  /** Names the table for screen readers. */
  caption: string;
  columns: IColumnEx<T>[];
  rows: T[];
  rowKey: (row: T) => React.Key;
  empty: string;
}

/**
 * One definition for both layouts: a table, and on a phone one card per row with the header beside each value.
 * The first column names the row. The roles are spelled out because the phone layout's CSS drops the built-in ones.
 */
export const DataTableEx = <T,>({ caption, columns, rows, rowKey, empty }: IProps<T>) => {
  if (rows.length === 0) {
    return <p className="table-ex-empty">{empty}</p>;
  }
  return (
    <div className="table-ex-scroll">
      <table className="table-ex" role="table">
        <caption className="visually-hidden">{caption}</caption>
        <thead role="rowgroup">
          <tr role="row">
            {columns.map(column => (
              <th key={column.key} scope="col" role="columnheader" className={column.numeric ? 'table-ex-number' : undefined}>
                {column.header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody role="rowgroup">
          {rows.map(row => (
            <tr key={rowKey(row)} role="row">
              {columns.map(column => (
                <td key={column.key} role="cell" data-label={column.header} className={column.numeric ? 'table-ex-number' : undefined}>
                  <div>{column.render(row)}</div>
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};
