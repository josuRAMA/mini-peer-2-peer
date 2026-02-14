var = 192.168.20.2/24
reseau =  192.168.1.0
tsiky = 192.168.11.22
sudo iptables -F
sudo iptables -A  FORWARD -j ACCEPT
sudo ip addr flush dev eth0
sudo ip route flush table main
sudo ip neigh flush all
sudo ip addr add $var dev eth0
sudo su 
echo 1 >proc/sys/net/ipv4/ip_forward
exit
sudo ip route add $reseau via $tsiky   
