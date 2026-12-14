const express = require("express");
const router = express.Router();
const pool = require('./db')
const isText = (v) => typeof v === "string" && v.trim().length > 0

const COLUMNS = 'id, name, description, access_level, can_manage_courses'
const isLevel = (v) => Number.isInteger(Number(v)) && Number(v) >= 1 && Number(v) <= 10
const isBool = (v) => typeof v === 'boolean'
const isId = (v) => Number.isInteger(Number(v)) && Number(v) > 0

router.get('/', async (req, res) => {
    const { name, access_level, can_manage_courses } = req.query
    try {
        const data = await pool.query(`SELECT ${COLUMNS} FROM role WHERE ($1::varchar IS NULL OR name = $1) AND ($2::int IS NULL OR access_level = $2) AND ($3::boolean IS NULL OR can_manage_courses = $3) ORDER BY id`, [name, access_level, can_manage_courses])
        res.status(200).send(data.rows)
    } catch (err) {
        console.log(err)
        res.sendStatus(500)
    }
})

router.get('/:id', async (req, res) => {
    if (!isId(req.params.id)) return res.status(400).send({ error: "Role ID must be a positive integer" })
    try {
        const data = await pool.query(`SELECT ${COLUMNS} FROM role WHERE id = $1`, [req.params.id])
        if (data.rows.length === 0) return res.sendStatus(404)
        res.status(200).send(data.rows[0])
    } catch (err) {
        console.log(err)
        res.sendStatus(500)
    }
})

router.post('/', async (req, res) => {
    const { name, description, access_level, can_manage_courses } = req.body || {}
    if (!isText(name) || !isLevel(access_level) || (can_manage_courses !== undefined && !isBool(can_manage_courses))) {
        return res.status(400).send({ error: "Enter a valid role name and access level (1-10)" })
    }
    try {
        const data = await pool.query(`INSERT INTO role (name, description, access_level, can_manage_courses) VALUES ($1, $2, $3, COALESCE($4, FALSE)) RETURNING ${COLUMNS}`, [name, description ?? null, access_level, can_manage_courses])
        res.status(201).send(data.rows[0])
    } catch (err) {
        if (err.code === '23505') return res.status(409).send({ error: "Role name already exists" })
        console.log(err)
        res.sendStatus(500)
    }
})

router.put("/:id", async (req, res) => {
    if (!isId(req.params.id)) return res.status(400).send({ error: "Role ID must be a positive integer" })
    const { name, description, access_level, can_manage_courses } = req.body || {}
    if (!isText(name) || !isLevel(access_level) || !isBool(can_manage_courses)) {
        return res.status(400).send({ error: "Enter a valid role name, access level (1-10), and can_manage_courses" })
    }
    try {
        const data = await pool.query(`UPDATE role SET name = $1, description = $2, access_level = $3, can_manage_courses = $4 WHERE id = $5 RETURNING ${COLUMNS}`, [name, description ?? null, access_level, can_manage_courses, req.params.id])
        if (data.rows.length === 0) return res.sendStatus(404)
        res.status(200).send(data.rows[0])
    } catch (err) {
        if (err.code === '23505') return res.status(409).send({ error: "Role name already exists" })
        console.log(err)
        res.sendStatus(500)
    }
});

router.patch("/:id", async (req, res) => {
    if (!isId(req.params.id)) return res.status(400).send({ error: "Role ID must be a positive integer" })
    const { name, description, access_level, can_manage_courses } = req.body || {}
    if ((name !== undefined && !isText(name)) || (access_level !== undefined && !isLevel(access_level)) || (can_manage_courses !== undefined && !isBool(can_manage_courses))) {
        return res.status(400).send({ error: "Enter valid role fields" })
    }
    try {
        const data = await pool.query(`UPDATE role SET name = COALESCE($1, name), description = COALESCE($2, description), access_level = COALESCE($3, access_level), can_manage_courses = COALESCE($4, can_manage_courses) WHERE id = $5 RETURNING ${COLUMNS}`, [name, description, access_level, can_manage_courses, req.params.id])
        if (data.rows.length === 0) return res.sendStatus(404)
        res.status(200).send(data.rows[0])
    } catch (err) {
        if (err.code === '23505') return res.status(409).send({ error: "Role name already exists" })
        console.log(err)
        res.sendStatus(500)
    }
});

router.delete("/:id", async (req, res) => {
    if (!isId(req.params.id)) return res.status(400).send({ error: "Role ID must be a positive integer" })
    try {
        const data = await pool.query(`DELETE FROM role WHERE id = $1 RETURNING ${COLUMNS}`, [req.params.id])
        if (data.rows.length === 0) return res.sendStatus(404)
        res.status(200).send(data.rows[0])
    } catch (err) {
        console.log(err)
        res.sendStatus(500)
    }
});

module.exports = router