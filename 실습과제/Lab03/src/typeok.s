// 타입 오류 없음 (Lab 5)
let int x = 0; bool b = true; string s = "ok"; in
    x = x + 1;
    if (x > 0 & b) then
        print s;
    else
        print -x;
    while (x < 3) x = x + 1;
    print x;
end;
