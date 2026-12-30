# General Rules

## Adding operations
- Any operation with an argument described as vector (ex. a position or velocity) must take in the vector and not it's components
- If possible, block definitions should read somewhat like a written sentence (ex. `teleport {player} to {position}`)
- If there is *any* way to make an operation work with a type in a logical manner, do so (ex. `Vec3 - Vec3`)