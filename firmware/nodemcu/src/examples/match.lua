-- Sanitized NodeMCU example. Configure placeholders before flashing.
data="Heat:3542,Ligt:1999"

heat,light=data:match("Heat:(%d+),Ligt:(%d+)")

print(heat,light)
