const express = require('express')
const path = require('path')
const pool = require('./src/db')
const port = 3000
const roleRouter = require('./src/role')
const app = express()
app.use(express.json())


app.use('/items', roleRouter)
app.use(express.static(path.join(__dirname, 'public')))

app.get('/setup', async (req, res) => {
    try {
        await pool.query(`CREATE TABLE role (id SERIAL PRIMARY KEY, name VARCHAR(50) NOT NULL UNIQUE, description VARCHAR(255), access_level INTEGER NOT NULL CHECK (access_level BETWEEN 1 AND 10), can_manage_courses BOOLEAN NOT NULL DEFAULT FALSE);`)
        res.status(200).send({message: "Successfully created role table"})
    } catch (error) {
        console.log(error)
        res.sendStatus(500)
    }
})

app.get('/mayhem', async (req, res) => {
    try {
        await pool.query(`DROP TABLE IF EXISTS role`)
       res.status(200).send({message: "Successfully deleted role table"})
    } catch (error) {
        console.log(error)
        res.sendStatus(500)
    }
})

app.listen(port, () => console.log(`http://localhost:${port}`))
