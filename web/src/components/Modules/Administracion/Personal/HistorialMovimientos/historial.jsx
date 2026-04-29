import React, { useState } from 'react'
import Card from '@utilitiesComponents/card/Card'
import Table from '@utilitiesComponents/table/Table'
import { Mov, columnsMov, data, columns, CURRENT_TITLE } from '@utils/historial.utils'

const Historial = () => {
  const [typeRender, setTypeRender] = useState(0)

  const handleFormChange = () => {
    setTypeRender(1)
  }

  const handleRowClicked = (row) => {
    console.log(row);
    handleFormChange()
  }

  return (
    <div>
      <Card title={CURRENT_TITLE[typeRender]} back={typeRender > 0 ? () => setTypeRender(0) : null} show={typeRender === 0}>
        {typeRender === 0 && (
          <>
            <Table columns={columns} data={data} rowClick={handleRowClicked} />
          </>
        )}
        {typeRender === 1 && (
          <>
            <Table columns={columnsMov} data={Mov} />
          </>
        )}
      </Card>
    </div>
  )
}

export default Historial
