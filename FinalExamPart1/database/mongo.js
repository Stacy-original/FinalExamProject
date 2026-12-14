db = db.getSiblingDB("LMSDB");

db.roles.drop();
db.counters.drop();

db.createCollection("roles", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["_id", "name", "access_level", "can_manage_courses"],
      properties: {
        _id:                { bsonType: "number" },
        name:               { bsonType: "string", maxLength: 50 },
        description:        { bsonType: "string", maxLength: 255 },
        access_level:       { bsonType: "number", minimum: 1, maximum: 10 },
        can_manage_courses: { bsonType: "bool" }
      }
    }
  }
});
db.roles.createIndex({ name: 1 }, { unique: true });

db.roles.insertMany([
  { _id: 1, name: "Administrator", description: "Full access to the whole LMS, manages users and settings", access_level: 10, can_manage_courses: true },
  { _id: 2, name: "Instructor", description: "Creates courses, uploads materials and grades students", access_level: 7,  can_manage_courses: true },
  { _id: 3, name: "Teaching Assistant", description: "Helps the instructor with grading and the forum", access_level: 5, can_manage_courses: false },
  { _id: 4, name: "Student", description: "Takes courses, submits assignments, sees own grades", access_level: 2, can_manage_courses: false },
  { _id: 5, name: "Guest", description: "Can only look at public course pages", access_level: 1, can_manage_courses: false }
]);

db.counters.insertOne({ _id: "role_id", seq: 5 });
