-- Sanitized NodeMCU example. Configure placeholders before flashing.
a = 20
b = 20

function my_add(a,c)
  return a+c
end

print(my_add(a,b))
